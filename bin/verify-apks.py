#!/usr/bin/env python3
import hashlib
import struct
import subprocess
import sys
from pathlib import Path
from tempfile import TemporaryDirectory
from zipfile import ZipFile


APP = Path(__file__).resolve().parents[1] / "app"
ASSETS = APP / "src/main/assets"
ABIS = {"arm64-v8a": 183, "armeabi-v7a": 40, "x86_64": 62, "x86": 3}


def check(condition, message):
    if not condition:
        raise SystemExit(message)


def sha256(stream):
    with stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def elf_digest(data, abi):
    is_64 = abi in {"arm64-v8a", "x86_64"}
    check(data[:6] == b"\x7fELF" + bytes([2 if is_64 else 1, 1])
          and int.from_bytes(data[18:20], "little") == ABIS[abi], f"wrong ELF ABI: {abi}")
    phoff = struct.unpack_from("<Q" if is_64 else "<I", data, 32 if is_64 else 28)[0]
    entsize, count = struct.unpack_from("<HH", data, 54 if is_64 else 42)
    loads = [offset for offset in range(phoff, phoff + count * entsize, entsize)
             if struct.unpack_from("<I", data, offset)[0] == 1]
    minimum = 16384 if is_64 else 4096
    check(loads and all(struct.unpack_from("<Q" if is_64 else "<I", data,
                                          offset + (48 if is_64 else 28))[0] >= minimum
                        for offset in loads), f"wrong ELF page alignment: {abi}")
    return hashlib.sha256(data).hexdigest()


def main(directories):
    core_modules = {"github.com/exclavenetwork/exclave-core/v5", "github.com/exclavenetwork/libexclavecore"}
    pins = {fields[0]: fields[1] for line in (APP.parent / "library/core/go.mod").read_text().splitlines()
            if len(fields := line.removeprefix("require ").split()) >= 2 and fields[0] in core_modules}
    check(pins.keys() == core_modules, "missing core pins")
    with ZipFile(APP / "libs/libexclavecore.aar") as aar, TemporaryDirectory() as temp:
        check(aar.getinfo("classes.jar").file_size > 0, "missing Go bindings")
        native = {}
        for abi in ABIS:
            path = aar.extract(f"jni/{abi}/libgojni.so", temp)
            info = subprocess.check_output(["go", "version", "-m", path], text=True)
            for module, version in pins.items():
                check(f"\tdep\t{module}\t{version}\t" in info, f"{abi}: wrong {module} revision")
            native[abi] = {
                "libgojni.so": elf_digest(Path(path).read_bytes(), abi),
                "libnaive.so": elf_digest((APP / f"src/main/jniLibs/{abi}/libnaive.so").read_bytes(), abi),
            }

    assets = {"mozilla_included.pem": sha256((ASSETS / "mozilla_included.pem").open("rb"))}
    for name in ("geoip", "geosite"):
        base = f"owenclave-core/{name}"
        assets[base + ".dat"] = (ASSETS / (base + ".sha256sum.txt")).read_text().strip().lower()

    for directory in directories:
        seen = set()
        for apk in sorted(Path(directory).glob("*.apk")):
            with ZipFile(apk) as archive:
                abis = {path.split("/")[1] for path in archive.namelist()
                        if path.startswith("lib/") and path.endswith(("/libgojni.so", "/libnaive.so"))}
                check(len(abis) == 1 and abis <= ABIS.keys() and not seen & abis,
                      f"{apk}: unexpected or duplicate ABI: {abis}")
                abi = abis.pop()
                for name, expected in native[abi].items():
                    check(sha256(archive.open(f"lib/{abi}/{name}")) == expected, f"{apk}: wrong {name}")
                for name, expected in assets.items():
                    check(sha256(archive.open(f"assets/{name}")) == expected, f"{apk}: wrong {name}")
                seen.add(abi)
                print(f"{apk}: {abi}, native libraries and assets verified")
        check(seen == ABIS.keys(), f"{directory}: missing ABI splits: {ABIS.keys() - seen}")


if __name__ == "__main__":
    check(len(sys.argv) > 1, f"usage: {sys.argv[0]} APK-DIR [APK-DIR ...]")
    main(sys.argv[1:])

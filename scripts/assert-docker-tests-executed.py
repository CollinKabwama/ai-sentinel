#!/usr/bin/env python3
"""Fail when required Docker integration suites executed zero tests or were skipped."""

from __future__ import annotations

import sys
import xml.etree.ElementTree as ET
from pathlib import Path

REQUIRED = (
    "dev.aisentinel.validation.DistributedQuarantineValidationTest",
    "dev.aisentinel.validation.DistributedMultiClientStateConsistencyValidationTest",
    "dev.aisentinel.validation.RedisStoredStateCompatibilityValidationTest",
    "dev.aisentinel.validation.Redis8CompatibilityValidationTest",
    "dev.aisentinel.validation.KafkaPublisherValidationTest",
)


def main() -> int:
    reports = Path("ai-sentinel-spring-boot-starter/target/surefire-reports")
    if not reports.is_dir():
        print(f"Missing surefire reports: {reports}", file=sys.stderr)
        return 1

    failures: list[str] = []
    for classname in REQUIRED:
        xml_path = reports / f"TEST-{classname}.xml"
        if not xml_path.is_file():
            failures.append(f"{classname}: report not found ({xml_path})")
            continue
        root = ET.parse(xml_path).getroot()
        tests = int(root.attrib.get("tests", "0"))
        skipped = int(root.attrib.get("skipped", "0"))
        failures_n = int(root.attrib.get("failures", "0"))
        errors = int(root.attrib.get("errors", "0"))
        print(
            f"{classname}: tests={tests} skipped={skipped} "
            f"failures={failures_n} errors={errors}"
        )
        if tests <= 0:
            failures.append(f"{classname}: executed zero tests")
        if classname.endswith(".RedisStoredStateCompatibilityValidationTest") and not any(
            case.get("name") == "sameStoreResumesSharedWritesAfterRedisPause" for case in root.iter("testcase")
        ):
            failures.append(f"{classname}: missing same-instance recovery test")
        if skipped:
            failures.append(f"{classname}: skipped={skipped}")
        if failures_n or errors:
            failures.append(f"{classname}: failures={failures_n} errors={errors}")

    if failures:
        print("Required Docker suites did not execute successfully:", file=sys.stderr)
        for item in failures:
            print(f"  - {item}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

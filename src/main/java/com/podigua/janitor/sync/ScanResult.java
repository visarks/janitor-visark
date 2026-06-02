package com.podigua.janitor.sync;

import java.util.List;

public record ScanResult(List<FileCompareNode> nodes) {
}

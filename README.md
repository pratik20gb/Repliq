<div align="center">

# Repliq

### Find duplicate files. Reclaim disk space.

A lightweight, read-only duplicate file finder built with Java.

![Java](https://img.shields.io/badge/Java-25-ED8B00?style=flat-square)
![Maven](https://img.shields.io/badge/Maven-3.9+-C71A36?style=flat-square)
![Platform](https://img.shields.io/badge/Platform-Cross--Platform-555555?style=flat-square)
![Dependencies](https://img.shields.io/badge/Runtime_Dependencies-Zero-2EA043?style=flat-square)

[Overview](#overview) · [Getting Started](#getting-started) · [Architecture](#architecture) · [Performance](#performance) · [Technical Insights](#technical-insights)

</div>

---

## Overview

Repliq is a command-line utility designed to identify duplicate files across directories, regardless of their names or locations.

Its architecture follows a multi-stage detection strategy that progressively eliminates unnecessary comparisons and minimizes disk reads.

### Design principles

- **Read-only** — Original files remain untouched.
- **Content-oriented** — File names and extensions do not determine equality.
- **Efficient** — Expensive operations are reserved for potential duplicates.
- **Lightweight** — Built using the Java standard library.
- **Cross-platform** — Designed for Windows, Linux and macOS.

## Getting Started

### Requirements

- JDK 25
- Apache Maven 3.9+

### Installation

```bash
git clone https://github.com/pratik20gb/Repliq.git
cd Repliq
mvn clean compile
```

### Usage

```bash
java -cp target/classes io.github.pratik20gb.repliq.Repliq <directory>
```

**Windows**

```powershell
java -cp target/classes io.github.pratik20gb.repliq.Repliq "C:\Users\Public\Documents"
```

**Linux / macOS**

```bash
java -cp target/classes io.github.pratik20gb.repliq.Repliq ~/Downloads
```

Repliq recursively scans the supplied directory, including nested folders.

---

## Architecture

Repliq's detection pipeline is designed around three stages.

```mermaid
flowchart TD
    A[Input Directory] --> B[Recursive Directory Scan]
    B --> C[Regular Files]
    C --> D[Group by File Size]
    D --> E{Shared Size?}
    E -- No --> F[Exclude]
    E -- Yes --> G[SHA-256 Fingerprinting]
    G --> H{Matching Hash?}
    H -- No --> F
    H -- Yes --> I[Byte-by-Byte Comparison]
    I --> J{Identical Content?}
    J -- No --> F
    J -- Yes --> K[Confirmed Duplicates]

    style A fill:#1e293b,color:#ffffff
    style K fill:#166534,color:#ffffff
    style F fill:#7f1d1d,color:#ffffff
```

> The diagram describes the complete detection design. Size-based groups are candidates until their contents have been verified.

### 01 — Size-based filtering

Two identical files must have the same size.

Repliq uses filesystem metadata to group files by their byte length, eliminating files with unique sizes before content comparison.

![Size-based grouping](Repliq-README/docs/images/size-groups.svg)

Consider the following directory.

| File | Size |
|---|---:|
| `hello.txt` | 12 B |
| `photos/copy.txt` | 12 B |
| `world.txt` | 5 B |

The resulting candidate group contains only two files.

```text
{12=[hello.txt, photos/copy.txt]}
```

The 5-byte file requires no further comparison.

### 02 — Content fingerprinting

Files sharing the same size can still contain completely different data.

SHA-256 produces a fixed-length, 256-bit fingerprint from file contents. Comparing fingerprints allows candidate groups to be narrowed further.

| File | Size | Illustrative fingerprint |
|---|---:|---|
| `hello.txt` | 12 B | `a8f2...` |
| `copy.txt` | 12 B | `a8f2...` |
| `notes.txt` | 12 B | `7bc1...` |

Only files sharing a fingerprint require final verification.

### 03 — Binary verification

A byte-by-byte comparison establishes whether two files contain identical data.

This final verification provides an additional safeguard against hash collisions.

```text
File A    48 65 6C 6C 6F
File B    48 65 6C 6C 6F
Result    Identical
```

---

## Performance

### Why filter by size first?

Consider a directory containing 100,000 files.

| Stage | Illustrative files remaining |
|---|---:|
| Directory scan | 100,000 |
| Shared file sizes | 8,000 |
| Matching fingerprints | 1,200 |
| Final verification | 1,200 |

In this example, size filtering eliminates **92% of files** before their contents need to be read.

Actual results depend on the dataset.

### Complexity

| Operation | Expected complexity |
|---|---|
| Directory traversal | O(n) |
| Size grouping | O(n) |
| Candidate filtering | O(n) |
| Content hashing | O(b) |
| Size index memory | O(n) |

Where `n` represents the number of filesystem entries and `b` represents the total candidate bytes processed during hashing.

### Memory considerations

Repliq uses Java Streams for directory traversal, allowing paths to be processed incrementally.

The size index retains file paths and metadata rather than entire file contents.

A 10 GB file can therefore participate in size-based filtering without loading 10 GB into memory.

---

## Technical Insights

### Java Streams and functional interfaces

Repliq uses functional interfaces to separate file selection, processing and grouping.

![Java functional interface execution](Repliq-README/docs/images/scan-calls.svg)

| Operation | Functional interface | Method | Responsibility |
|---|---|---|---|
| `filter()` | `Predicate<Path>` | `test()` | Select regular files |
| `forEach()` | `Consumer<Path>` | `accept()` | Process each file |
| `computeIfAbsent()` | `Function<Long, List<Path>>` | `apply()` | Initialize missing groups |

### File indexing

The size index uses the following structure.

```java
Map<Long, List<Path>>
```

Each key represents a file size in bytes. Each value contains the paths associated with that size.

```java
fileBySize
    .computeIfAbsent(size, key -> new ArrayList<>())
    .add(path);
```

This allows files sharing a size to be grouped efficiently without manually checking whether a list already exists.

### Lazy evaluation

Java Streams defer intermediate operations until a terminal operation initiates processing.

This allows directory traversal and filtering to occur incrementally.

### Resource management

Directory streams are managed using try-with-resources, ensuring open filesystem resources are released when scanning finishes or an exception occurs.

---

## Key Concepts

| Term | Meaning |
|---|---|
| Metadata | Information about a file, including its size and timestamps. |
| Candidate | A file that could potentially have a duplicate. |
| Hash | A fixed-length fingerprint calculated from data. |
| SHA-256 | A hashing algorithm that produces a 256-bit fingerprint. |
| Hash collision | Two different inputs producing the same hash. |
| False positive | A file incorrectly identified as a duplicate. |
| Binary comparison | Comparing the actual bytes of two files. |
| Lazy evaluation | Delaying computation until its result is required. |
| Disk I/O | Operations that read or write data on storage devices. |

---

## Safety

Repliq is designed as a read-only analysis tool.

- No automatic file deletion.
- No modification of original file contents.
- No external file uploads.
- Local filesystem processing.

Always verify duplicate candidates before removing files, particularly when working with backups or important documents.

---

## Technology Stack

| Component | Technology |
|---|---|
| Language | Java 25 |
| Build system | Apache Maven |
| Filesystem access | Java NIO |
| Data processing | Stream API |
| Indexing | Java Collections Framework |
| Fingerprinting design | SHA-256 |

---

<div align="center">

**Repliq**

Built with Java by [Pratik Raj](https://github.com/pratik20gb)

</div>
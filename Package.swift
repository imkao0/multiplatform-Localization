// swift-tools-version:5.9
import PackageDescription

let package = Package(
    name: "multiplatform-Localization",
    platforms: [
        .iOS(.v14),
        .macOS(.v11)
    ],
    products: [
        .library(
            name: "LocCore",
            targets: ["LocCore"]
        )
    ],
    targets: [
        .binaryTarget(
            name: "LocCore",
            path: "./build/XCFrameworks/release/LocCore.xcframework"
        )
    ]
)

# Kyassasin Control System

KCS is an Android-native starter for managing Node.js WhatsApp bots without Termux.

## Project status
This repository contains an **early engineering scaffold**, not a finished bot manager. It is not yet verified to build or run on a physical Android device.

Planned capabilities: import bot folders, embedded Node.js, multi-bot controls, WhatsApp pairing-code UI, logs, and Android foreground-service operation.

## Compatibility warning
The initial native-runtime integration is designed around nodejs-mobile Android core v18.20.4. That is Node 18, not Node 24. It is **not compatible by assumption** with the user's existing Node 24 / Baileys 7.3.0 project. Node ABI, native addons, package APIs, and Baileys compatibility must be tested before claiming support.

The current multi-bot design is a single Node runtime with module lifecycle hooks, not separate OS processes. A bot must expose explicit start/stop hooks; arbitrary bot projects will not automatically become safely multi-instance.

## Cloud build
GitHub Actions workflow: Actions → Android Build → Run workflow. Supply a direct download URL for a compatible nodejs-mobile Android core ZIP (v18.20.4). The workflow looks for node.h and libnode.so, then runs Gradle and uploads a debug APK artifact.

The workflow only compiles the current scaffold. A successful build does **not** mean Baileys import, npm dependency installation, pairing, multi-bot isolation, or background reliability have been validated.

## Security
Imported bot code executes with the app's permissions. Only import code you trust. Do not put WhatsApp session files, passwords, API keys, or credentials in this public repository.

## Required validation before release
- Verify nodejs-mobile library/API linkage and JNI entry point.
- Test Android 16 foreground-service behavior and notification permission.
- Implement a real bot lifecycle manager and output streaming.
- Test Baileys pairing-code login and reconnect.
- Resolve Node 20/22/24 support and native npm dependency handling.
- Test multi-bot operation on an ARM64 device.


Cloud build workflow updated: Android NDK is installed via sdkmanager.

SDK package setup corrected for the cloud runner.

Cloud build retriggered after correcting SDK package list parsing.

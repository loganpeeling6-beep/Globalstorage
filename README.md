# Global Storage

A client-side Fabric mod for Minecraft Java Edition 1.21.11.

## Features
- Press **G** to open a 27-slot (3 x 9) local storage screen.
- Left-click moves or swaps the selected hotbar stack.
- Right-click moves one item at a time.
- Storage is saved locally in `.minecraft/global-storage.dat` and shared across worlds and servers on the same computer.
- No server installation is needed to open and view the local storage screen.

## Inventory and multiplayer behaviour
- **Single-player:** transfers are applied to the integrated server's player inventory, rather than only changing the client display. This is intended to prevent ghost items caused by client-only inventory edits.
- **Multiplayer:** the screen is view-only. A remote server owns and validates its players' inventories, so a client-only mod cannot safely insert locally stored items into a server inventory. The mod deliberately blocks transfers on remote servers instead of making changes that are likely to be rejected or become ghost items.
- The local storage file is shared across worlds and servers. It is not uploaded to any server.

## Build
Use Java 21 and the Gradle version configured by the project:
`gradle build`

The GitHub Actions workflow builds the project when files are pushed. Open the repository's **Actions** tab and download the artifact from a successful run.

## Install
Copy the built JAR from `build/libs` into your Minecraft `mods` folder. Install Fabric Loader and Fabric API for Minecraft 1.21.11.

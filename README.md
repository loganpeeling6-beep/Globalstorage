# Global Storage

A client-side Fabric mod for Minecraft Java Edition 1.21.11.

## Features
- Press **G** to open a 27-slot (3 x 9) local storage screen.
- Left-click moves or swaps the selected hotbar stack.
- Right-click moves one item at a time.
- Storage is saved locally in `global-storage.dat` and shared across worlds and multiplayer servers on this computer.
- No server mod or plugin is required for the local storage screen.

## Important multiplayer limitation
This is client-side local storage. On multiplayer servers, the server controls the authoritative player inventory. The mod can move items between its local storage and the client player's selected hotbar slot, but server rules, anti-cheat systems, or inventory synchronization may prevent or undo those changes. It does not create server-authorized item transfers or duplicate items.

## Build
Use Java 21 and Gradle 9.2.1:
`gradle build`

The GitHub Actions workflow builds the project when files are pushed. Open the repository's **Actions** tab and download the artifact from a successful run.

## Install
Copy the built JAR from `build/libs` into your Minecraft `mods` folder. Install Fabric Loader and Fabric API for Minecraft 1.21.11.

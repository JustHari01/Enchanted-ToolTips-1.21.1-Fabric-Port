# Enchanted ToolTips (UNOFFICIAL)

Client-side Fabric 1.21.1 port of [Enchanted ToolTips by kyrptonaught](https://github.com/kyrptonaught/EnchantedToolTips/tree/d358b5aeb52564bd74948758ff776919cd4c1b6a). MIT. Independent of the original author.

Install Java 21, Fabric Loader 0.16.14 or later and Fabric API. Kyrpt Config is bundled. Optional Mod Menu provides settings. Open settings in a world to edit descriptions for the current registry. JSON5 files remain in config/enchantedtooltips.

Hold Shift over enchanted gear, books or an enchanting table offer to inspect descriptions, levels, supported items and source. Custom descriptions override translations. Item groups use registry tag names. Removed enchantments discarded by Minecraft before rendering cannot be recovered.

Build with Gradle 8.14.3 and Java 21 using gradle clean build. The port reads enchantment components and world registries, adds mace descriptions and repairs Chilean Spanish JSON.

AI tools assisted with porting, testing and documentation.

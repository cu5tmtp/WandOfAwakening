# World of Awakening

Did you ever want to turn blocks into living mobs? Well, whatever your answer to that question was, now you can!

## KubeJS Integration

The mod comes with built-in **KubeJS** integration, allowing you to create custom wands with their own block whitelists and properties.

Add the following script to your `kubejs/startup_scripts/` folder:

```js
StartupEvents.registry('item', event => {
  event.create('stone_wand', 'woa:wand')        // makes a new wand with the id kubejs:stone_wand
    .displayName('Wand of Stone')
    .whitelist([                                // the blocks this wand can awaken, as a list inside []
      'minecraft:stone',                        // a single block, written as its block id
      '#minecraft:logs'                         // every block in a block tag, written with a # in front
    ])
    .includeConfigWhitelist(false)              // true = can also awaken the blocks allowed in the mod's config, false = only the list above
    .maxDurability(128)                         // the wand breaks after awakening 128 blocks; leave this line out to make it unbreakable

  event.create('forest_wand', 'woa:wand')
    .displayName('Wand of the Forest')
    .whitelist('#minecraft:leaves')             // a single entry also works without the []
    .texture('kubejs:item/forest_wand')         // your own flat texture: kubejs/assets/kubejs/textures/item/forest_wand.png
    .rarity('rare')                             // colours the name like a rare item
    .glow(true)                                 // adds the enchantment shimmer
    .tooltip('Awakens leaves')
})

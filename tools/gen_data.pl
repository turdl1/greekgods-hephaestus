#!/usr/bin/perl
# Generates recipes, loot tables, worldgen, damage types and tags for Greek Gods 1.1.
# Run from the project root: perl tools/gen_data.pl
use strict;
use warnings;
use File::Path qw(make_path);

my $D = "src/main/resources/data";

sub write_file {
    my ($path, $content) = @_;
    my ($dir) = $path =~ m{^(.*)/};
    make_path($dir);
    open(my $fh, '>', $path) or die "$path: $!";
    print $fh $content;
    close($fh);
}

sub id { my $x = shift; return $x =~ /:/ ? $x : "greekgods:$x"; }

sub ingredient {
    my $x = shift;
    return $x =~ /^#/ ? qq("$x") : '"' . id($x) . '"';
}

sub shapeless {
    my ($name, $result, $count, @ingredients) = @_;
    my $list = join(',', map { ingredient($_) } @ingredients);
    my $rid = id($result);
    write_file("$D/greekgods/recipe/$name.json",
        qq({"type":"minecraft:crafting_shapeless","category":"misc","ingredients":[$list],"result":{"id":"$rid","count":$count}}\n));
}

sub shaped {
    my ($ns, $name, $result, $count, $pattern, %key) = @_;
    my $pat = join(',', map { qq("$_") } @$pattern);
    my $keys = join(',', map { qq("$_":) . ingredient($key{$_}) } sort keys %key);
    my $rid = id($result);
    write_file("$D/$ns/recipe/$name.json",
        qq({"type":"minecraft:crafting_shaped","category":"misc","pattern":[$pat],"key":{$keys},"result":{"id":"$rid","count":$count}}\n));
}

sub cooking {
    my ($ns, $name, $type, $input, $result, $time, $xp) = @_;
    my $in = id($input);
    my $out = id($result);
    write_file("$D/$ns/recipe/$name.json",
        qq({"type":"minecraft:$type","category":"food","ingredient":"$in","result":{"id":"$out"},"experience":$xp,"cookingtime":$time}\n));
}

sub cook_all {
    my ($ns, $base, $input, $result) = @_;
    cooking($ns, $base, "smelting", $input, $result, 200, 0.35);
    cooking("greekgods", "${base}_from_smoking", "smoking", $input, $result, 100, 0.35);
    cooking("greekgods", "${base}_from_campfire_cooking", "campfire_cooking", $input, $result, 600, 0.35);
}

sub smithing {
    my ($name, $base, $shard, $result) = @_;
    my $b = $base =~ /^#/ ? qq("$base") : '"' . id($base) . '"';
    my $s = id($shard);
    my $r = id($result);
    write_file("$D/greekgods/recipe/$name.json",
        qq({"type":"minecraft:smithing_transform","template":"greekgods:ichor_forging_template","base":$b,"addition":"$s","result":{"id":"$r"}}\n));
}

# ---- Demeter: materials and baking ----------------------------------------------------------------
shapeless("fabric", "fabric", 1, ("cotton") x 4);
shapeless("flour", "flour", 1, "minecraft:wheat");
shapeless("dough", "dough", 2, "flour", "flour", "minecraft:water_bucket");
cook_all("minecraft", "bread", "dough", "minecraft:bread");          # replaces the vanilla 3-wheat bread recipe
cook_all("greekgods", "roasted_beetroot", "minecraft:beetroot", "roasted_beetroot");
cook_all("greekgods", "roasted_pumpkin", "minecraft:pumpkin", "roasted_pumpkin");

shaped("minecraft", "cake", "minecraft:cake", 1, ["MMM", "SES", "FFF"], M => "minecraft:milk_bucket", S => "minecraft:sugar", E => "minecraft:egg", F => "flour");
shapeless_vanilla("cookie", "minecraft:cookie", 8, "flour", "flour", "minecraft:cocoa_beans", "minecraft:sugar");
shapeless_vanilla("pumpkin_pie", "minecraft:pumpkin_pie", 1, "flour", "minecraft:sugar", "minecraft:pumpkin", "minecraft:egg");

sub shapeless_vanilla {
    my ($name, $result, $count, @ingredients) = @_;
    my $list = join(',', map { ingredient($_) } @ingredients);
    write_file("$D/minecraft/recipe/$name.json",
        qq({"type":"minecraft:crafting_shapeless","category":"misc","ingredients":[$list],"result":{"id":"$result","count":$count}}\n));
}

shapeless("sweet_roll", "sweet_roll", 1, "flour", "flour", "minecraft:sugar");
shapeless("sugar_cookie", "sugar_cookie", 4, "flour", "flour", "minecraft:sugar", "minecraft:sugar");
shapeless("apple_pie", "apple_pie", 1, "flour", "minecraft:sugar", "minecraft:apple", "minecraft:egg");
shapeless("sweet_berry_tart", "sweet_berry_tart", 1, "flour", "minecraft:sugar", ("minecraft:sweet_berries") x 3);
shapeless("glow_berry_tart", "glow_berry_tart", 1, "flour", "minecraft:sugar", ("minecraft:glow_berries") x 3);
shapeless("chocolate_pastry", "chocolate_pastry", 1, "flour", "minecraft:sugar", "minecraft:cocoa_beans", "minecraft:cocoa_beans");
shapeless("melon_tart", "melon_tart", 1, "flour", "minecraft:sugar", ("minecraft:melon_slice") x 3);
shapeless("honey_pastry", "honey_pastry", 1, "flour", "minecraft:sugar", "minecraft:honey_bottle");
shaped("greekgods", "chocolate_cake", "chocolate_cake", 1, ["MMM", "SFS", "CEC"],
    M => "minecraft:milk_bucket", S => "minecraft:sugar", C => "minecraft:cocoa_beans", E => "minecraft:egg", F => "flour");
# The design lists 11 ingredients; a 3x3 grid holds 9, so Flour is reduced to 1 (documented in DESIGN-1.1.md).

# ---- Demeter: stews and salads --------------------------------------------------------------------
shapeless("pumpkin_stew", "pumpkin_stew", 1, "minecraft:pumpkin", "minecraft:potato", "#greekgods:mushrooms", "minecraft:bowl");
shapeless("hearty_mushroom_stew", "hearty_mushroom_stew", 1, "minecraft:brown_mushroom", "minecraft:red_mushroom", "minecraft:potato", "minecraft:bowl");
shapeless("vegetable_stew", "vegetable_stew", 1, "minecraft:carrot", "minecraft:potato", "minecraft:beetroot", "#greekgods:mushrooms", "minecraft:bowl");
shapeless("mushroom_beetroot_soup", "mushroom_beetroot_soup", 1, "#greekgods:mushrooms", "minecraft:beetroot", "minecraft:bowl");
shapeless("spiced_mushroom_stew", "spiced_mushroom_stew", 1, "#greekgods:mushrooms", "minecraft:cocoa_beans", "minecraft:sugar", "minecraft:bowl");
shapeless("golden_vegetable_stew", "golden_vegetable_stew", 1, "minecraft:carrot", "minecraft:potato", "minecraft:beetroot", "minecraft:golden_carrot", "minecraft:bowl");
shapeless("berry_salad", "berry_salad", 1, "minecraft:sweet_berries", "minecraft:apple", "minecraft:melon_slice", "minecraft:bowl");
shapeless("glow_berry_salad", "glow_berry_salad", 1, "minecraft:glow_berries", "minecraft:melon_slice", "minecraft:apple", "minecraft:bowl");
shapeless("melon_salad", "melon_salad", 1, "minecraft:melon_slice", "minecraft:melon_slice", "minecraft:sweet_berries", "minecraft:bowl");
shapeless("apple_salad", "apple_salad", 1, "minecraft:apple", "minecraft:melon_slice", "minecraft:sweet_berries", "minecraft:bowl");
write_file("$D/greekgods/tags/item/mushrooms.json", qq({"values":["minecraft:brown_mushroom","minecraft:red_mushroom"]}\n));

# ---- Demeter: orchard -----------------------------------------------------------------------------
shaped("greekgods", "golden_apple_sapling", "golden_apple_sapling", 1, ["GAG", "ASA", "GAG"],
    G => "minecraft:gold_block", A => "minecraft:golden_apple", S => "minecraft:oak_sapling");

# ---- Athena gear ----------------------------------------------------------------------------------
shaped("greekgods", "aegis", "aegis", 1, ["IDI", "ISI", " I "], I => "steel_ingot", D => "refined_diamond", S => "minecraft:shield");
shaped("greekgods", "athena_spear", "athena_spear", 1, [" ID", " SI", "S  "], D => "refined_diamond", I => "steel_ingot", S => "minecraft:stick");

# ---- Fine Silver armor ----------------------------------------------------------------------------
shaped("greekgods", "fine_silver_chestplate", "fine_silver_chestplate", 1, ["I I", "III", "III"], I => "fine_silver_ingot");
shaped("greekgods", "fine_silver_leggings", "fine_silver_leggings", 1, ["III", "I I", "I I"], I => "fine_silver_ingot");
shaped("greekgods", "fine_silver_boots", "fine_silver_boots", 1, ["I I", "I I"], I => "fine_silver_ingot");

# ---- Divine equipment (Smithing Table) ------------------------------------------------------------
for my $piece (qw(helmet chestplate leggings boots)) {
    smithing("athena_divine_$piece", "steel_$piece", "divine_shard_athena", "athena_divine_$piece");
    smithing("demeter_divine_$piece", "silver_$piece", "divine_shard_demeter", "demeter_divine_$piece");
}
smithing("divine_spear", "athena_spear", "divine_shard_athena", "divine_spear");
smithing("divine_aegis", "aegis", "divine_shard_athena", "divine_aegis");
smithing("divine_sickle", "silver_hoe", "divine_shard_demeter", "divine_sickle");

# ---- Ichor forging --------------------------------------------------------------------------------
write_file("$D/greekgods/recipe/ichor_forging.json",
    qq({"type":"greekgods:ichor_forging","template":"greekgods:ichor_forging_template","base":"#greekgods:ichor_forgeable","addition":"greekgods:ichor"}\n));
write_file("$D/greekgods/tags/item/ichor_forgeable.json", qq({"values":[) . join(',', map { qq("$_") }
    qw(#minecraft:swords #minecraft:axes #minecraft:pickaxes #minecraft:shovels #minecraft:hoes
       #minecraft:head_armor #minecraft:chest_armor #minecraft:leg_armor #minecraft:foot_armor
       minecraft:bow minecraft:crossbow minecraft:trident minecraft:shield minecraft:mace minecraft:fishing_rod
       greekgods:athena_spear greekgods:divine_spear greekgods:aegis greekgods:divine_aegis)) . "]}\n");

# ---- Loot tables ----------------------------------------------------------------------------------
my $mature = '{"condition":"minecraft:block_state_property","block":"greekgods:cotton_crop","properties":{"age":"7"}}';
write_file("$D/greekgods/loot_table/blocks/cotton_crop.json", qq({"type":"minecraft:block","pools":[)
    . qq({"rolls":1,"entries":[{"type":"minecraft:alternatives","children":[{"type":"minecraft:item","name":"greekgods:cotton","conditions":[$mature],"functions":[{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":1,"max":3}}]},{"type":"minecraft:item","name":"greekgods:cotton_seeds"}]}]},)
    . qq({"rolls":1,"entries":[{"type":"minecraft:item","name":"greekgods:cotton_seeds","functions":[{"function":"minecraft:apply_bonus","enchantment":"minecraft:fortune","formula":"minecraft:binomial_with_bonus_count","parameters":{"extra":3,"probability":0.5714286}}]}],"conditions":[$mature]})
    . qq(],"functions":[{"function":"minecraft:explosion_decay"}]}\n));
write_file("$D/greekgods/loot_table/blocks/wild_cotton.json", qq({"type":"minecraft:block","pools":[)
    . qq({"rolls":1,"entries":[{"type":"minecraft:item","name":"greekgods:cotton","functions":[{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":1,"max":2}},{"function":"minecraft:apply_bonus","enchantment":"minecraft:fortune","formula":"minecraft:uniform_bonus_count","parameters":{"bonusMultiplier":1}}]}]},)
    . qq({"rolls":1,"entries":[{"type":"minecraft:item","name":"greekgods:cotton_seeds","functions":[{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":1,"max":2}}]}]})
    . qq(],"functions":[{"function":"minecraft:explosion_decay"}]}\n));
write_file("$D/greekgods/loot_table/blocks/golden_apple_sapling.json",
    qq({"type":"minecraft:block","pools":[{"rolls":1,"entries":[{"type":"minecraft:item","name":"greekgods:golden_apple_sapling"}],"conditions":[{"condition":"minecraft:survives_explosion"}]}]}\n));
my $shears = '{"condition":"minecraft:any_of","terms":[{"condition":"minecraft:match_tool","predicate":{"items":"minecraft:shears"}},{"condition":"minecraft:match_tool","predicate":{"predicates":{"minecraft:enchantments":[{"enchantments":"minecraft:silk_touch","levels":{"min":1}}]}}}]}';
write_file("$D/greekgods/loot_table/blocks/golden_apple_leaves.json", qq({"type":"minecraft:block","pools":[{"rolls":1,"entries":[{"type":"minecraft:alternatives","children":[)
    . qq({"type":"minecraft:item","name":"greekgods:golden_apple_leaves","conditions":[$shears]},)
    . qq({"type":"minecraft:item","name":"greekgods:golden_apple_sapling","conditions":[{"condition":"minecraft:survives_explosion"},{"condition":"minecraft:random_chance","chance":0.025}]})
    . qq(]}]}]}\n));
write_file("$D/greekgods/loot_table/blocks/chocolate_cake.json", qq({"type":"minecraft:block","pools":[]}\n));

# Divine treasure (Luck of the Sea): stacks of valuables, enchanted books singly.
write_file("$D/greekgods/loot_table/gameplay/divine_treasure.json", qq({"type":"minecraft:fishing","pools":[{"rolls":1,"entries":[)
    . qq({"type":"minecraft:item","name":"minecraft:diamond","weight":10,"functions":[{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":1,"max":4}}]},)
    . qq({"type":"minecraft:item","name":"minecraft:emerald","weight":20,"functions":[{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":3,"max":10}}]},)
    . qq({"type":"minecraft:item","name":"minecraft:gold_ingot","weight":20,"functions":[{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":3,"max":8}}]},)
    . qq({"type":"minecraft:item","name":"minecraft:lapis_lazuli","weight":20,"functions":[{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":6,"max":16}}]},)
    . qq({"type":"minecraft:item","name":"minecraft:book","weight":10,"functions":[{"function":"minecraft:enchant_randomly"}]},)
    . qq({"type":"minecraft:item","name":"greekgods:monster_essence","weight":10,"functions":[{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":2,"max":5}}]})
    . qq(]}]}\n));

# ---- Worldgen: wild cotton patches ----------------------------------------------------------------
write_file("$D/greekgods/worldgen/configured_feature/wild_cotton_patch.json",
    qq({"type":"minecraft:random_patch","config":{"tries":48,"xz_spread":5,"y_spread":2,"feature":{"feature":{"type":"minecraft:simple_block","config":{"to_place":{"type":"minecraft:simple_state_provider","state":{"Name":"greekgods:wild_cotton"}}}},"placement":[{"type":"minecraft:block_predicate_filter","predicate":{"type":"minecraft:all_of","predicates":[{"type":"minecraft:matching_blocks","blocks":"minecraft:air"},{"type":"minecraft:matching_blocks","offset":[0,-1,0],"blocks":["minecraft:grass_block","minecraft:dirt","minecraft:coarse_dirt"]}]}}]}}}\n));
write_file("$D/greekgods/worldgen/placed_feature/wild_cotton_patch.json",
    qq({"feature":"greekgods:wild_cotton_patch","placement":[{"type":"minecraft:rarity_filter","chance":24},{"type":"minecraft:in_square"},{"type":"minecraft:heightmap","heightmap":"WORLD_SURFACE_WG"},{"type":"minecraft:biome"}]}\n));

# ---- Damage type ----------------------------------------------------------------------------------
write_file("$D/greekgods/damage_type/wall_slam.json",
    qq({"exhaustion":0.1,"message_id":"greekgods.wall_slam","scaling":"when_caused_by_living_non_player"}\n));

# ---- Block tags -----------------------------------------------------------------------------------
write_file("$D/minecraft/tags/block/crops.json", qq({"replace":false,"values":["greekgods:cotton_crop"]}\n));
write_file("$D/minecraft/tags/block/bee_growables.json", qq({"replace":false,"values":["greekgods:cotton_crop"]}\n));
write_file("$D/minecraft/tags/block/maintains_farmland.json", qq({"replace":false,"values":["greekgods:cotton_crop"]}\n));
write_file("$D/minecraft/tags/block/mineable/hoe.json", qq({"replace":false,"values":["greekgods:golden_apple_leaves"]}\n));
write_file("$D/minecraft/tags/block/sword_efficient.json", qq({"replace":false,"values":["greekgods:wild_cotton","greekgods:golden_apple_leaves"]}\n));

print "Data written.\n";

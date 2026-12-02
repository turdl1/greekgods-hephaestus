#!/usr/bin/perl
# Generates item definitions, item/block models and blockstates for the Greek Gods 1.1 content.
# Run from the project root: perl tools/gen_assets.pl
use strict;
use warnings;
use File::Path qw(make_path);

my $A = "src/main/resources/assets/greekgods";

sub write_file {
    my ($path, $content) = @_;
    my ($dir) = $path =~ m{^(.*)/};
    make_path($dir);
    open(my $fh, '>', $path) or die "$path: $!";
    print $fh $content;
    close($fh);
}

sub item_def {
    my ($id, $model) = @_;
    $model //= "greekgods:item/$id";
    write_file("$A/items/$id.json", qq({"model":{"type":"minecraft:model","model":"$model"}}\n));
}

sub item_model {
    my ($id, $parent, $texture) = @_;
    $texture //= "greekgods:item/$id";
    write_file("$A/models/item/$id.json", qq({"parent":"minecraft:item/$parent","textures":{"layer0":"$texture"}}\n));
}

my @generated = qw(
    cotton cotton_seeds fabric flour dough divine_shard_athena divine_shard_demeter
    roasted_beetroot roasted_pumpkin sweet_roll sugar_cookie apple_pie sweet_berry_tart glow_berry_tart
    chocolate_pastry melon_tart honey_pastry pumpkin_stew hearty_mushroom_stew vegetable_stew
    mushroom_beetroot_soup spiced_mushroom_stew golden_vegetable_stew berry_salad glow_berry_salad
    melon_salad apple_salad chocolate_cake aegis divine_aegis
    athena_divine_helmet athena_divine_chestplate athena_divine_leggings athena_divine_boots
    demeter_divine_helmet demeter_divine_chestplate demeter_divine_leggings demeter_divine_boots
    fine_silver_chestplate fine_silver_leggings fine_silver_boots
);
for my $id (@generated) {
    item_model($id, "generated");
    item_def($id);
}

for my $id (qw(athena_spear divine_spear divine_sickle)) {
    item_model($id, "handheld");
    item_def($id);
}

item_model("wild_cotton", "generated", "greekgods:block/wild_cotton");
item_def("wild_cotton");
item_model("golden_apple_sapling", "generated", "greekgods:block/golden_apple_sapling");
item_def("golden_apple_sapling");
item_def("golden_apple_leaves", "greekgods:block/golden_apple_leaves");

# ---- block models -------------------------------------------------------------------------------
for my $stage (0 .. 3) {
    write_file("$A/models/block/cotton_crop_stage$stage.json",
        qq({"parent":"minecraft:block/crop","textures":{"crop":"greekgods:block/cotton_crop_stage$stage"}}\n));
}
write_file("$A/models/block/wild_cotton.json", qq({"parent":"minecraft:block/cross","textures":{"cross":"greekgods:block/wild_cotton"}}\n));
write_file("$A/models/block/golden_apple_sapling.json",
    qq({"parent":"minecraft:block/cross","textures":{"cross":"greekgods:block/golden_apple_sapling"}}\n));
write_file("$A/models/block/golden_apple_leaves.json",
    qq({"parent":"minecraft:block/cube_all","textures":{"all":"greekgods:block/golden_apple_leaves"}}\n));
write_file("$A/models/block/golden_apple_leaves_ripe.json",
    qq({"parent":"minecraft:block/cube_all","textures":{"all":"greekgods:block/golden_apple_leaves_ripe"}}\n));

my $cake_tex = '"particle":"greekgods:block/chocolate_cake_side","bottom":"greekgods:block/chocolate_cake_bottom","top":"greekgods:block/chocolate_cake_top","side":"greekgods:block/chocolate_cake_side","inside":"greekgods:block/chocolate_cake_inner"';
write_file("$A/models/block/chocolate_cake.json", qq({"parent":"minecraft:block/cake","textures":{$cake_tex}}\n));
for my $slice (1 .. 6) {
    write_file("$A/models/block/chocolate_cake_slice$slice.json", qq({"parent":"minecraft:block/cake_slice$slice","textures":{$cake_tex}}\n));
}

# ---- blockstates --------------------------------------------------------------------------------
my %crop_stage = (0 => 0, 1 => 0, 2 => 1, 3 => 1, 4 => 2, 5 => 2, 6 => 2, 7 => 3);
my @crop = map { qq("age=$_":{"model":"greekgods:block/cotton_crop_stage$crop_stage{$_}"}) } 0 .. 7;
write_file("$A/blockstates/cotton_crop.json", '{"variants":{' . join(',', @crop) . "}}\n");
write_file("$A/blockstates/wild_cotton.json", qq({"variants":{"":{"model":"greekgods:block/wild_cotton"}}}\n));
write_file("$A/blockstates/golden_apple_sapling.json",
    qq({"variants":{"stage=0":{"model":"greekgods:block/golden_apple_sapling"},"stage=1":{"model":"greekgods:block/golden_apple_sapling"}}}\n));
my @leaves = map { qq("age=$_":{"model":"greekgods:block/golden_apple_leaves) . ($_ == 3 ? '_ripe' : '') . '"}' } 0 .. 3;
write_file("$A/blockstates/golden_apple_leaves.json", '{"variants":{' . join(',', @leaves) . "}}\n");
my @cake = map { qq("bites=$_":{"model":"greekgods:block/chocolate_cake) . ($_ == 0 ? '' : "_slice$_") . '"}' } 0 .. 6;
write_file("$A/blockstates/chocolate_cake.json", '{"variants":{' . join(',', @cake) . "}}\n");

# ---- equipment ----------------------------------------------------------------------------------
for my $name (qw(athena_divine demeter_divine)) {
    write_file("$A/equipment/$name.json",
        qq({"layers":{"humanoid_leggings":[{"texture":"greekgods:$name"}],"humanoid":[{"texture":"greekgods:$name"}]}}\n));
}

print "Assets written.\n";

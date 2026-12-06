use strict; use warnings; use JSON::PP;
my $file = $ARGV[0];
local $/; open my $fh, '<', $file or die; my $j = decode_json(<$fh>); close $fh;
my %add;
my %remove = map { $_ => 1 } qw(tooltip.greekgods.ichor tooltip.greekgods.copper.tool greekgods.book.open key.greekgods.frost_wave effect.greekgods.frost_cooldown greekgods.altar.tip);
my %set = (
  "tooltip.greekgods.crystallized_honey" => "Grants Absorption when eaten.",
  "tooltip.greekgods.athena_spear" => "+1 reach. Can be thrown, and takes trident enchantments.",
  "tooltip.greekgods.divine_spear" => "+1 reach. Can be thrown, and takes trident enchantments.",
  "tooltip.greekgods.aegis" => "Take 15% less damage while blocking. Sworn to Athena, it slows the attackers it blocks.",
  "tooltip.greekgods.divine_aegis" => "Take 25% less damage while blocking. Sworn to Athena, it slows the attackers it blocks.",
  "tooltip.greekgods.cotton_seeds" => "Wild Cotton grows in plains, savannas and meadows.",
  "tooltip.greekgods.golden_apple_sapling" => "Right-click ripe leaves for Golden Apples.",
  "tooltip.greekgods.ichor_forging_template" => "Used at the Smithing Table for Ichor Forging and divine equipment.",
  "tooltip.greekgods.divine_trident" => "+1 reach. Can be thrown, and takes trident enchantments. Hits harder when thrown.",
  "tooltip.greekgods.bident" => "+1 reach. Can be thrown, and takes trident enchantments. Hits harder when thrown.",
  "tooltip.greekgods.helm_of_darkness" => "Invisible while sneaking. -10% fire damage. Full set (with Hades Level 9): Lord of the Dead.",
);
my %names = (
  bident => "Bident", divine_trident => "Divine Trident", helm_of_darkness => "Helm of Darkness",
  map({ ("divine_shard_$_" => "Divine Shard of " . ucfirst) } qw(hermes zeus dionysus poseidon hades)),
);
my %armor = (hermes => "Hermes", zeus => "Zeus", dionysus => "Dionysus", poseidon => "Poseidon", hades => "Hades");
my %perPiece = (
  hermes => "Each piece: 3% faster. Full set (with Hermes Level 9): Talaria.",
  zeus => "Each piece: 5% chance to shock attackers. Full set (with Zeus Level 9): Stormborn.",
  dionysus => "Each piece: beneficial potions last 5% longer. Full set (with Dionysus Level 9): Maenad.",
  poseidon => "Each piece: faster swimming. Full set (with Poseidon Level 9): Tideborn.",
  hades => "Each piece: -10% fire damage. Full set (with Hades Level 9): Lord of the Dead.",
);
for my $g (keys %armor) {
  for my $p (qw(helmet chestplate leggings boots)) {
    next if $g eq 'hades' && $p eq 'helmet';
    $names{"${g}_divine_$p"} = "$armor{$g} Divine " . ucfirst($p);
    $set{"tooltip.greekgods.${g}_divine_$p"} = $perPiece{$g};
  }
}
$add{"item.greekgods.$_"} = $names{$_} for keys %names;
$add{"block.greekgods.ichor_farmland"} = "Ichor Farmland";
$add{"block.greekgods.ichor_soil"} = "Ichor-Infused Soil";
for my $g (qw(hephaestus athena demeter hermes zeus dionysus poseidon hades)) { $add{"block.greekgods.${g}_idol"} = "Idol of " . ucfirst $g; }
$add{"entity.greekgods.athena_spear"} = "Spear of Athena";
$add{"entity.greekgods.divine_spear"} = "Divine Spear";
$add{"entity.greekgods.divine_trident"} = "Divine Trident";
$add{"entity.greekgods.bident"} = "Bident";
$add{"effect.greekgods.charged"} = "Charged";
$add{"effect.greekgods.intoxicated"} = "Intoxicated";
$add{"effect.greekgods.shadow_form"} = "Shadow Form";
$add{"effect.greekgods.searing"} = "Searing";
$add{"key.greekgods.bound_power"} = "Use Bound Power";
my %powers = (forgeheart => "Forgeheart", aegis_stance => "Aegis Stance", frost_wave => "Frost Wave", cycle_of_seasons => "Cycle of Seasons",
  windstep => "Windstep", wrath_of_olympus => "Wrath of Olympus", intoxication => "Intoxication", tidal_surge => "Tidal Surge", shadow_step => "Shadow Step");
$add{"key.greekgods.power.$_"} = "Use $powers{$_}" for keys %powers;
my %potions = (styx_water => ["Styx Water"], fire_poison => ["Fire Poison"], venom => ["Venom"], crippling_poison => ["Crippling Poison"],
  enfeebling_poison => ["Enfeebling Poison"], withering_poison => ["Withering Poison"]);
for my $p (keys %potions) {
  my $n = $potions{$p}[0];
  $add{"item.minecraft.potion.effect.$p"} = $n;
  $add{"item.minecraft.splash_potion.effect.$p"} = "Splash $n";
  $add{"item.minecraft.lingering_potion.effect.$p"} = "Lingering $n";
  $add{"item.minecraft.tipped_arrow.effect.$p"} = "Arrow of $n";
}
delete $j->{$_} for keys %remove;
$j->{$_} = $set{$_} for keys %set;
for (keys %add) { $j->{$_} = $add{$_} unless exists $j->{$_}; }
open my $out, '>', $file or die;
print $out JSON::PP->new->canonical->indent->indent_length(2)->space_after->utf8->encode($j);
close $out;

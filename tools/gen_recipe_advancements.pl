use strict; use warnings; use JSON::PP;
my $json = JSON::PP->new->canonical->pretty;
for my $file (glob "recipe/*.json") {
   my ($name) = $file =~ m{recipe/(.+)\.json$};
   local $/; open my $fh, '<', $file or die; my $r = decode_json(<$fh>); close $fh;
   my %items;
   my $collect; $collect = sub {
      my $v = shift;
      if (!ref $v) { $items{$v} = 1 if defined $v && $v =~ /^#?[a-z0-9_.-]+:[a-z0-9_\/.-]+$/; }
      elsif (ref $v eq 'ARRAY') { $collect->($_) for @$v; }
      elsif (ref $v eq 'HASH') { $collect->($v->{item} // $v->{tag} && "#$v->{tag}") if exists $v->{item} || exists $v->{tag}; }
   };
   for my $k (qw(ingredient ingredients template base addition grid_ingredients refining_agent)) { $collect->($r->{$k}) if exists $r->{$k}; }
   if (ref $r->{key} eq 'HASH') { $collect->($_) for values %{$r->{key}}; }
   my %criteria = (has_the_recipe => {trigger => "minecraft:recipe_unlocked", conditions => {recipe => "greekgods:$name"}});
   my @req = ("has_the_recipe");
   for my $item (sort keys %items) {
      next if $item eq 'greekgods:ichor_forging_template' && $name ne 'ichor_forging_template' && 0;
      (my $key = "has_$item") =~ s/[^a-z0-9_]/_/g;
      $criteria{$key} = {trigger => "minecraft:inventory_changed", conditions => {items => [{items => $item}]}};
      push @req, $key;
   }
   warn "no ingredients: $name\n" if @req == 1;
   my $adv = {parent => "minecraft:recipes/root", criteria => \%criteria, requirements => [\@req], rewards => {recipes => ["greekgods:$name"]}};
   open my $out, '>', "advancement/recipes/$name.json" or die; print $out $json->encode($adv); close $out;
}

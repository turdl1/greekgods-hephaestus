#!/bin/bash
# Generates spear and aegis item model JSON. Run from assets/greekgods.
set -e
# Third-person spear/trident transforms are the vanilla trident ones, shifted because these models sit 8,11,8 px away
# from the special trident model (drawn around the item-space corner). First person keeps the tip up.
DISP_IN='"display":{"thirdperson_righthand":{"rotation":[0,60,0],"translation":[0.07,6,0.93],"scale":[1,1,1]},"thirdperson_lefthand":{"rotation":[0,60,0],"translation":[0.07,6,1.07],"scale":[1,1,1]},"firstperson_righthand":{"rotation":[0,-90,25],"translation":[-3,17,1],"scale":[1,1,1]},"firstperson_lefthand":{"rotation":[0,90,-25],"translation":[13,17,1],"scale":[1,1,1]},"gui":{"rotation":[15,-25,-5],"translation":[2,3,0],"scale":[0.65,0.65,0.65]},"fixed":{"rotation":[0,180,0],"translation":[-2,4,-5],"scale":[0.5,0.5,0.5]},"ground":{"rotation":[0,0,0],"translation":[4,4,2],"scale":[0.25,0.25,0.25]}}'
DISP_THROW='"display":{"thirdperson_righthand":{"rotation":[0,90,180],"translation":[0,-6,1],"scale":[1,1,1]},"thirdperson_lefthand":{"rotation":[0,90,180],"translation":[0,-6,1],"scale":[1,1,1]}}'
SH='{"from":[7.5,-16,7.5],"to":[8.5,9,8.5],"faces":{"north":{"uv":[7,0,8,16],"texture":"#shaft"},"south":{"uv":[7,0,8,16],"texture":"#shaft"},"east":{"uv":[7,0,8,16],"texture":"#shaft"},"west":{"uv":[7,0,8,16],"texture":"#shaft"},"down":{"uv":[7,7,8,8],"texture":"#shaft"}}}'

box() {
  echo "{\"from\":[$1],\"to\":[$2],\"faces\":{\"north\":{\"texture\":\"#head\"},\"south\":{\"texture\":\"#head\"},\"east\":{\"texture\":\"#head\"},\"west\":{\"texture\":\"#head\"},\"up\":{\"texture\":\"#head\"},\"down\":{\"texture\":\"#head\"}}}"
}

template() { # name elements
  echo "{\"textures\":{\"particle\":\"#head\"},\"elements\":[$2],$DISP_IN}" > "models/item/$1_template_in_hand.json"
  echo "{\"parent\":\"greekgods:item/$1_template_in_hand\",$DISP_THROW}" > "models/item/$1_template_throwing.json"
}

template spear "$SH,$(box 7.25,8,7.25 8.75,9.5,8.75),$(box 6.5,9.5,7.75 9.5,11.5,8.25),$(box 7.75,9.5,6.5 8.25,11.5,9.5),$(box 7,11.5,7.75 9,13,8.25),$(box 7.75,11.5,7 8.25,13,9),$(box 7.5,13,7.75 8.5,14.5,8.25),$(box 7.75,13,7.5 8.25,14.5,8.5),$(box 7.75,14.5,7.75 8.25,15.5,8.25)"
template trident "$SH,$(box 5,9,7.5 11,10,8.5),$(box 7.5,10,7.5 8.5,15,8.5),$(box 5,10,7.5 6,13.5,8.5),$(box 10,10,7.5 11,13.5,8.5)"
template bident "$SH,$(box 6,9,7.5 10,10,8.5),$(box 6,10,7.5 7,14,8.5),$(box 9,10,7.5 10,14,8.5)"

for pair in athena_spear:spear divine_spear:spear divine_trident:trident bident:bident; do
  s=${pair%%:*}
  t=${pair##*:}
  for v in in_hand throwing; do
    echo "{\"parent\":\"greekgods:item/${t}_template_$v\",\"textures\":{\"shaft\":\"greekgods:item/${s}_shaft\",\"head\":\"greekgods:item/${s}_head\"}}" > "models/item/${s}_$v.json"
  done
  if [ ! -f "models/item/$s.json" ]; then
    echo "{\"parent\":\"minecraft:item/generated\",\"textures\":{\"layer0\":\"greekgods:item/$s\"}}" > "models/item/$s.json"
  fi
  echo "{\"model\":{\"type\":\"minecraft:select\",\"property\":\"minecraft:display_context\",\"cases\":[{\"when\":[\"gui\",\"ground\",\"fixed\"],\"model\":{\"type\":\"minecraft:model\",\"model\":\"greekgods:item/$s\"}}],\"fallback\":{\"type\":\"minecraft:condition\",\"property\":\"minecraft:using_item\",\"on_true\":{\"type\":\"minecraft:model\",\"model\":\"greekgods:item/${s}_throwing\"},\"on_false\":{\"type\":\"minecraft:model\",\"model\":\"greekgods:item/${s}_in_hand\"}}}}" > "items/$s.json"
done

# ---- Aegis: a crude round shield in the vanilla shield's frame (front face is south, handle behind it).
F() { echo "\"$1\":{\"uv\":[$2],\"texture\":\"#$3\"}"; }
num() { awk "BEGIN{printf \"%.2f\", $1}"; }
plate() { # x1 y1 x2 y2
  local u1 u2 v1 v2
  u1=$(num "(($1)+1)*16/18")
  u2=$(num "(($3)+1)*16/18")
  v1=$(num "(17-($4))*16/18")
  v2=$(num "(17-($2))*16/18")
  echo "{\"from\":[$1,$2,9],\"to\":[$3,$4,10],\"faces\":{$(F south "$u1,$v1,$u2,$v2" face),$(F north "$u1,$v1,$u2,$v2" back),$(F east 0,0,1,16 rim),$(F west 0,0,1,16 rim),$(F up 0,0,16,1 rim),$(F down 0,0,16,1 rim)}}"
}
AE="$(plate 4 -1 12 17),$(plate 2 0 4 16),$(plate 12 0 14 16),$(plate 1 1 2 15),$(plate 14 1 15 15),$(plate 0 2 1 14),$(plate 15 2 16 14),$(plate -1 4 0 12),$(plate 16 4 17 12)"
AE="$AE,{\"from\":[6,6,10],\"to\":[10,10,11],\"faces\":{$(F south 4,4,12,12 boss),$(F east 0,0,2,8 boss),$(F west 0,0,2,8 boss),$(F up 0,0,8,2 boss),$(F down 0,0,8,2 boss)}}"
AE="$AE,{\"from\":[7,5,4],\"to\":[9,11,9],\"faces\":{$(F north 0,0,2,6 back),$(F east 0,0,5,6 back),$(F west 0,0,5,6 back),$(F up 0,0,2,5 back),$(F down 0,0,2,5 back)}}"
echo "{\"textures\":{\"particle\":\"#face\"},\"elements\":[$AE],\"display\":{\"thirdperson_righthand\":{\"rotation\":[0,90,0],\"translation\":[10,6,-4],\"scale\":[1,1,1]},\"thirdperson_lefthand\":{\"rotation\":[0,90,0],\"translation\":[10,6,12],\"scale\":[1,1,1]},\"firstperson_righthand\":{\"rotation\":[0,180,5],\"translation\":[-10,2,-10],\"scale\":[1.25,1.25,1.25]},\"firstperson_lefthand\":{\"rotation\":[0,180,5],\"translation\":[10,0,-10],\"scale\":[1.25,1.25,1.25]}}}" > models/item/aegis_template.json
echo '{"parent":"greekgods:item/aegis_template","display":{"thirdperson_righthand":{"rotation":[45,155,0],"translation":[-3.49,11,-2],"scale":[1,1,1]},"thirdperson_lefthand":{"rotation":[45,155,0],"translation":[11.51,7,2.5],"scale":[1,1,1]},"firstperson_righthand":{"rotation":[0,180,-5],"translation":[-15,5,-11],"scale":[1.25,1.25,1.25]},"firstperson_lefthand":{"rotation":[0,180,-5],"translation":[5,5,-11],"scale":[1.25,1.25,1.25]}}}' > models/item/aegis_template_blocking.json

for s in aegis divine_aegis; do
  for v in held:aegis_template blocking:aegis_template_blocking; do
    echo "{\"parent\":\"greekgods:item/${v##*:}\",\"textures\":{\"face\":\"greekgods:item/${s}_face\",\"back\":\"greekgods:item/${s}_back\",\"rim\":\"greekgods:item/${s}_rim\",\"boss\":\"greekgods:item/${s}_boss\"}}" > "models/item/${s}_${v%%:*}.json"
  done
  echo "{\"model\":{\"type\":\"minecraft:select\",\"property\":\"minecraft:display_context\",\"cases\":[{\"when\":[\"gui\",\"ground\",\"fixed\"],\"model\":{\"type\":\"minecraft:model\",\"model\":\"greekgods:item/$s\"}}],\"fallback\":{\"type\":\"minecraft:condition\",\"property\":\"minecraft:using_item\",\"on_true\":{\"type\":\"minecraft:model\",\"model\":\"greekgods:item/${s}_blocking\"},\"on_false\":{\"type\":\"minecraft:model\",\"model\":\"greekgods:item/${s}_held\"}}}}" > "items/$s.json"
done

# ---- New flat items
for i in divine_shard_hermes divine_shard_zeus divine_shard_dionysus divine_shard_poseidon divine_shard_hades helm_of_darkness \
  hermes_divine_helmet hermes_divine_chestplate hermes_divine_leggings hermes_divine_boots \
  zeus_divine_helmet zeus_divine_chestplate zeus_divine_leggings zeus_divine_boots \
  dionysus_divine_helmet dionysus_divine_chestplate dionysus_divine_leggings dionysus_divine_boots \
  poseidon_divine_helmet poseidon_divine_chestplate poseidon_divine_leggings poseidon_divine_boots \
  hades_divine_chestplate hades_divine_leggings hades_divine_boots; do
  echo "{\"parent\":\"minecraft:item/generated\",\"textures\":{\"layer0\":\"greekgods:item/$i\"}}" > "models/item/$i.json"
  echo "{\"model\":{\"type\":\"minecraft:model\",\"model\":\"greekgods:item/$i\"}}" > "items/$i.json"
done
for g in hermes zeus dionysus poseidon hades; do
  echo "{\"layers\":{\"humanoid_leggings\":[{\"texture\":\"greekgods:${g}_divine\"}],\"humanoid\":[{\"texture\":\"greekgods:${g}_divine\"}]}}" > "equipment/${g}_divine.json"
done

# ---- Blocks: Ichor soil and farmland, idols
echo '{"variants":{"":{"model":"greekgods:block/ichor_soil"}}}' > blockstates/ichor_soil.json
echo '{"parent":"minecraft:block/cube_all","textures":{"all":"greekgods:block/ichor_soil"}}' > models/block/ichor_soil.json
echo '{"model":{"type":"minecraft:model","model":"greekgods:block/ichor_soil"}}' > items/ichor_soil.json
echo '{"variants":{"moisture=0":{"model":"greekgods:block/ichor_farmland"},"moisture=1":{"model":"greekgods:block/ichor_farmland"},"moisture=2":{"model":"greekgods:block/ichor_farmland"},"moisture=3":{"model":"greekgods:block/ichor_farmland"},"moisture=4":{"model":"greekgods:block/ichor_farmland"},"moisture=5":{"model":"greekgods:block/ichor_farmland"},"moisture=6":{"model":"greekgods:block/ichor_farmland"},"moisture=7":{"model":"greekgods:block/ichor_farmland_moist"}}}' > blockstates/ichor_farmland.json
echo '{"parent":"minecraft:block/template_farmland","textures":{"dirt":"greekgods:block/ichor_soil","top":"greekgods:block/ichor_farmland"}}' > models/block/ichor_farmland.json
echo '{"parent":"minecraft:block/template_farmland","textures":{"dirt":"greekgods:block/ichor_soil","top":"greekgods:block/ichor_farmland_moist"}}' > models/block/ichor_farmland_moist.json
echo '{"model":{"type":"minecraft:model","model":"greekgods:block/ichor_farmland"}}' > items/ichor_farmland.json

ibox() { echo "{\"from\":[$1],\"to\":[$2],\"faces\":{\"north\":{\"texture\":\"#all\"},\"south\":{\"texture\":\"#all\"},\"east\":{\"texture\":\"#all\"},\"west\":{\"texture\":\"#all\"},\"up\":{\"texture\":\"#all\"},\"down\":{\"texture\":\"#all\"$3}}}"; }
echo "{\"parent\":\"minecraft:block/block\",\"textures\":{\"particle\":\"#all\"},\"elements\":[$(ibox 3,0,3 13,3,13 ',"cullface":"down"'),$(ibox 5,3,5 11,13,11),$(ibox 4,9,6 12,11,10),$(ibox 5.5,13,5.5 10.5,16,10.5)]}" > models/block/idol.json
for g in hephaestus athena demeter hermes zeus dionysus poseidon hades; do
  echo "{\"parent\":\"greekgods:block/idol\",\"textures\":{\"all\":\"greekgods:block/${g}_idol\"}}" > "models/block/${g}_idol.json"
  echo "{\"variants\":{\"facing=north\":{\"model\":\"greekgods:block/${g}_idol\"},\"facing=east\":{\"model\":\"greekgods:block/${g}_idol\",\"y\":90},\"facing=south\":{\"model\":\"greekgods:block/${g}_idol\",\"y\":180},\"facing=west\":{\"model\":\"greekgods:block/${g}_idol\",\"y\":270}}}" > "blockstates/${g}_idol.json"
  echo "{\"model\":{\"type\":\"minecraft:model\",\"model\":\"greekgods:block/${g}_idol\"}}" > "items/${g}_idol.json"
done
echo done

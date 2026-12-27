-- Auf Wunsch des Teams: Die Frisur ist freiwillig ("Ohne" ist eine Glatze), Haare hinten gibt es nicht mehr,
-- und alle Nasen sitzen eine Spur kleiner.

-- Haare hinten: ausschalten und aus Avataren und gespeicherten Outfits entfernen. Die Ebene bleibt im Code,
-- damit die Verwaltung sie später wieder einschalten kann.
update cosmetics set updated_at = now(), enabled = false where category = 'HAIR_BACK';
update avatars set parts = parts - 'HAIR_BACK' where parts ? 'HAIR_BACK';
update avatar_looks set parts = parts - 'HAIR_BACK' where parts ? 'HAIR_BACK';

-- Nasen: Standardstufe 15 Prozentpunkte kleiner (bisher 80 %, jetzt 65 %), nie unter die Grenze von 40 %
update cosmetics set updated_at = now(), placement_size = greatest(40, placement_size - 15) where category = 'NOSE';

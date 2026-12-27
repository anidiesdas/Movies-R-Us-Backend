-- Abzeichen bringen keine Erfahrungspunkte mehr: Schon gutgeschriebene Punkte dafür entfallen.
-- Das Level folgt immer aus den Punkten; erreichte Abzeichen selbst bleiben.
delete from xp_events where source = 'BADGE_EARNED';

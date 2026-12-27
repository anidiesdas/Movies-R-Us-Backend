-- Meilensteine bringen wieder Erfahrungspunkte: sichtbare 25, versteckte 50. Schon erreichte werden hier
-- nachträglich gutgeschrieben. Ohne Punkte bleiben Level-Meilensteine und solche, die kein Abzeichen sind.
insert into xp_events (user_id, source, source_ref, points, created_at)
select b.user_id, 'MILESTONE_REACHED', m.key, case when m.hidden then 50 else 25 end, b.earned_at
from badges b
join milestones m on m.key = b.badge_key
where m.badge and m.type <> 'LEVEL_REACHED'
on conflict on constraint xp_events_source_unique do nothing;

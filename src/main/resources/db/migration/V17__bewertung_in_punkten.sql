-- Bewertet wird mit 0 bis 10 Punkten in halben Schritten statt mit 0,5 bis 5 Sternen. Ein Stern zählt zwei Punkte.
alter table entries drop constraint entries_rating_check;
alter table entries alter column rating type numeric(3, 1) using rating * 2;
alter table entries add constraint entries_rating_check
    check (rating is null or (rating between 0 and 10 and rating * 2 = floor(rating * 2)));

-- Zwei Meilensteine hießen nach Sternen; erreichte Abzeichen und ihre Erfahrungspunkte bleiben.
update milestones set key = 'TEN_POINTS_10' where key = 'FIVE_STARS_10';
update milestones set key = 'ZERO_POINTS' where key = 'HALF_STAR';
update badges set badge_key = 'TEN_POINTS_10' where badge_key = 'FIVE_STARS_10';
update badges set badge_key = 'ZERO_POINTS' where badge_key = 'HALF_STAR';
update xp_events set source_ref = 'TEN_POINTS_10' where source = 'BADGE_EARNED' and source_ref = 'FIVE_STARS_10';
update xp_events set source_ref = 'ZERO_POINTS' where source = 'BADGE_EARNED' and source_ref = 'HALF_STAR';

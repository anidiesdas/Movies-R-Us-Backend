-- Meilensteine und Cosmetics sind vorerst nicht verbunden; das Team verbindet sie später in der Verwaltung.
-- Bis dahin sind Teile mit unlock_type MILESTONE ohne milestone_id gesperrt. Avatare behalten, was sie tragen.
alter table cosmetics drop constraint cosmetics_milestone_check;
alter table cosmetics add constraint cosmetics_milestone_check
    check (unlock_type = 'MILESTONE' or milestone_id is null);

update cosmetics set milestone_id = null, updated_at = now() where milestone_id is not null;

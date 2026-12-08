alter table workspaces rename to teams;
alter table memberships rename column workspace_id to team_id;
alter table brands rename column workspace_id to team_id;
alter table meta_connections rename column workspace_id to team_id;

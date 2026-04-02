alter table change_requests
    add column if not exists review_status varchar(30),
    add column if not exists approval_status varchar(30),
    add column if not exists migration_status varchar(30),
    add column if not exists execution_status varchar(30);

alter table change_requests
    drop constraint if exists change_requests_status_check,
    drop constraint if exists change_requests_review_status_check,
    drop constraint if exists change_requests_approval_status_check,
    drop constraint if exists change_requests_migration_status_check,
    drop constraint if exists change_requests_execution_status_check;

update change_requests
set review_status = case status
    when 'REQUESTED' then 'PENDING'
    when 'IN_REVIEW' then 'IN_PROGRESS'
    when 'CHANGES_REQUESTED' then 'REJECTED'
    when 'REVIEWED' then 'APPROVED'
    when 'APPROVED' then 'APPROVED'
    when 'REJECTED' then 'APPROVED'
    when 'GENERATED' then 'APPROVED'
    when 'APPLIED' then 'APPROVED'
    when 'FAILED' then 'APPROVED'
    else 'NOT_REQUESTED'
end
where review_status is null;

update change_requests
set approval_status = case status
    when 'REVIEWED' then 'PENDING'
    when 'APPROVED' then 'APPROVED'
    when 'GENERATED' then 'APPROVED'
    when 'APPLIED' then 'APPROVED'
    when 'FAILED' then 'APPROVED'
    when 'REJECTED' then 'REJECTED'
    else 'NOT_REQUESTED'
end
where approval_status is null;

update change_requests
set migration_status = case status
    when 'APPROVED' then 'READY'
    when 'GENERATED' then 'READY'
    when 'APPLIED' then 'EXECUTED'
    when 'FAILED' then 'FAILED'
    else 'NOT_READY'
end
where migration_status is null;

update change_requests
set execution_status = case status
    when 'APPLIED' then 'SUCCESS'
    when 'FAILED' then 'FAILED'
    else 'NOT_STARTED'
end
where execution_status is null;

update change_requests
set status = case
    when status = 'DRAFT' then 'DRAFT'
    when status = 'CANCELLED' then 'CANCELLED'
    else 'SUBMITTED'
end;

alter table change_requests
    alter column review_status set not null,
    alter column approval_status set not null,
    alter column migration_status set not null,
    alter column execution_status set not null;

alter table change_requests
    add constraint change_requests_status_check
        check (status in ('DRAFT', 'SUBMITTED', 'CANCELLED')),
    add constraint change_requests_review_status_check
        check (review_status in ('NOT_REQUESTED', 'PENDING', 'IN_PROGRESS', 'REJECTED', 'APPROVED')),
    add constraint change_requests_approval_status_check
        check (approval_status in ('NOT_REQUESTED', 'PENDING', 'APPROVED', 'REJECTED')),
    add constraint change_requests_migration_status_check
        check (migration_status in ('NOT_READY', 'READY', 'EXECUTING', 'EXECUTED', 'FAILED', 'REJECTED')),
    add constraint change_requests_execution_status_check
        check (execution_status in ('NOT_STARTED', 'RUNNING', 'SUCCESS', 'FAILED', 'REJECTED', 'DRIFTED'));

alter table migration_mappings
    add column if not exists migration_status varchar(30);

update migration_mappings mm
set migration_status = case
    when cr.migration_status is not null then cr.migration_status
    when mm.generated_status = 'FAILED' then 'FAILED'
    else 'READY'
end
from change_requests cr
where mm.change_request_id = cr.id
  and mm.migration_status is null;

alter table migration_mappings
    alter column migration_status set not null;

alter table migration_mappings
    drop constraint if exists migration_mappings_migration_status_check;

alter table migration_mappings
    add constraint migration_mappings_migration_status_check
        check (migration_status in ('NOT_READY', 'READY', 'EXECUTING', 'EXECUTED', 'FAILED', 'REJECTED'));

alter table approval_histories
    drop constraint if exists approval_histories_previous_status_check,
    drop constraint if exists approval_histories_current_status_check;

update approval_histories
set previous_status = case previous_status
    when 'REVIEWED' then 'PENDING'
    when 'APPROVED' then 'APPROVED'
    when 'REJECTED' then 'REJECTED'
    when 'GENERATED' then 'APPROVED'
    when 'APPLIED' then 'APPROVED'
    when 'FAILED' then 'APPROVED'
    else 'NOT_REQUESTED'
end,
    current_status = case current_status
    when 'REVIEWED' then 'PENDING'
    when 'APPROVED' then 'APPROVED'
    when 'REJECTED' then 'REJECTED'
    when 'GENERATED' then 'APPROVED'
    when 'APPLIED' then 'APPROVED'
    when 'FAILED' then 'APPROVED'
    else 'NOT_REQUESTED'
end;

alter table approval_histories
    add constraint approval_histories_previous_status_check
        check (previous_status in ('NOT_REQUESTED', 'PENDING', 'APPROVED', 'REJECTED')),
    add constraint approval_histories_current_status_check
        check (current_status in ('NOT_REQUESTED', 'PENDING', 'APPROVED', 'REJECTED'));

alter table execution_histories
    drop constraint if exists execution_histories_execution_status_check;

alter table execution_histories
    add constraint execution_histories_execution_status_check
        check (execution_status in ('RUNNING', 'SUCCESS', 'FAILED', 'REJECTED', 'DRIFTED'));

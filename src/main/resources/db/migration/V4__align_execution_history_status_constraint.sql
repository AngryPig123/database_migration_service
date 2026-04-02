update execution_histories
set execution_status = 'SUCCESS'
where execution_status = 'APPLIED';

update execution_histories
set execution_status = 'RUNNING'
where execution_status = 'PENDING';

alter table execution_histories
drop constraint if exists execution_histories_execution_status_check;

alter table execution_histories
add constraint execution_histories_execution_status_check
check (execution_status in ('RUNNING', 'SUCCESS', 'FAILED', 'DRIFTED'));

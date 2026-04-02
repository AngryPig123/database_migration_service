alter table change_request_reviews
    drop constraint if exists change_request_reviews_review_type_check;

alter table change_request_reviews
    add constraint change_request_reviews_review_type_check
        check (review_type in (
            'REVIEW',
            'REVIEW_STARTED',
            'REVIEW_COMPLETED',
            'CHANGES_REQUESTED',
            'APPROVAL',
            'REJECTION'
        ));

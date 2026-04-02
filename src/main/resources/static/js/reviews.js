document.addEventListener("DOMContentLoaded", () => {
    const root = document.querySelector(".js-review-detail-root");
    if (!root || !window.dmsHttp || !window.dmsUi) {
        return;
    }

    const errorBox = document.querySelector(".js-review-error");
    const setText = (selector, value) => {
        const element = root.querySelector(selector);
        if (element) {
            element.textContent = value || "-";
        }
    };

    const renderTimeline = (selector, items, mapper) => {
        const container = root.querySelector(selector);
        if (!container) {
            return;
        }
        if (!items?.length) {
            container.innerHTML = '<div class="timeline-item"><div class="timeline-item__body">이력이 없습니다.</div></div>';
            return;
        }
        container.innerHTML = items.map(mapper).join("");
    };

    const loadDetail = async () => {
        try {
            const { response, payload } = await window.dmsHttp.getJson(root.dataset.detailUrl);
            if (!response.ok || !payload?.success) {
                throw new Error(payload?.error?.message || "리뷰 상세 정보를 불러오지 못했습니다.");
            }
            const data = payload.data;
            setText(".js-review-title", data.title);
            setText(".js-review-subtitle", `${data.projectCode} / ${data.environmentCode} / ${data.requestNo}`);
            setText(".js-meta-request-no", data.requestNo);
            const statusBox = root.querySelector(".js-meta-status");
            if (statusBox) {
                statusBox.innerHTML = window.dmsUi.renderStatusBadge(data.status === "REVIEWED" ? "PENDING" : data.status);
            }
            setText(".js-meta-project", `${data.projectCode} · ${data.projectName}`);
            setText(".js-meta-environment", `${data.environmentCode} · ${data.environmentName}`);
            setText(".js-meta-requester", `${data.requesterDisplayName} (${data.requesterUsername})`);
            setText(".js-meta-validation", data.validationResult);
            setText(".js-review-description", data.description);
            setText(".js-review-impact", data.impactSummary);
            setText(".js-review-rollback", data.rollbackPlan);
            setText(".js-review-ticket", data.ticketRef);
            const sqlBox = root.querySelector(".js-review-sql");
            if (sqlBox) {
                sqlBox.textContent = data.sqlContent || "--";
            }

            renderTimeline(".js-review-history", data.reviews, (item) => `
                <article class="timeline-item">
                    <div class="timeline-item__head">
                        <div class="timeline-item__title">${window.dmsUi.escapeHtml(item.reviewType)} · ${window.dmsUi.escapeHtml(item.reviewerDisplayName)}</div>
                        <div class="timeline-item__time">${window.dmsUi.escapeHtml(item.createdAt || "-")}</div>
                    </div>
                    <div class="timeline-item__body">${window.dmsUi.escapeHtml(item.comment || "코멘트 없음")}</div>
                </article>
            `);
            renderTimeline(".js-approval-history", data.approvals, (item) => `
                <article class="timeline-item">
                    <div class="timeline-item__head">
                        <div class="timeline-item__title">${window.dmsUi.escapeHtml(item.action)} · ${window.dmsUi.escapeHtml(item.actorDisplayName)}</div>
                        <div class="timeline-item__time">${window.dmsUi.escapeHtml(item.actedAt || "-")}</div>
                    </div>
                    <div class="timeline-item__body">${window.dmsUi.escapeHtml(item.reason || item.comment || "사유 없음")}</div>
                </article>
            `);
        } catch (error) {
            errorBox.textContent = error.message || "리뷰 상세 정보를 불러오지 못했습니다.";
            errorBox.classList.remove("is-hidden");
        }
    };

    loadDetail();
});

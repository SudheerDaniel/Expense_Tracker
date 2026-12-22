-- Applied manually to production (Neon) on 2026-12-18/19.
-- Required by BudgetRepository.upsertBudget (ON CONFLICT (user_id, month, year)).

ALTER TABLE budget ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE budget ALTER COLUMN budget_amount SET NOT NULL;
ALTER TABLE budget ADD CONSTRAINT uq_budget_user_month_year UNIQUE (user_id, month, year );

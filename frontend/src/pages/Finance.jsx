import { useEffect, useMemo, useState } from "react";
import { Bar, BarChart, Cell, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import Modal from "../components/Modal";
import IconArtwork from "../components/IconArtwork";
import StatusDot from "../components/StatusDot";
import api from "../api/axios";

const chartPalette = ["#476E66", "#708A83", "#D4956A", "#ACADB1", "#5B9BD5", "#C17A50"];

const voucherTypeOptions = ["DONATION", "EXPENSE", "ADJUSTMENT", "TRANSFER"];
const ruleTypeOptions = ["DONATION_MAPPING", "EXPENSE_MAPPING", "RECURRING_VOUCHER"];
const recurrenceOptions = ["WEEKLY", "MONTHLY", "QUARTERLY"];

const emptyVoucherDraft = {
  id: null,
  voucherType: "DONATION",
  voucherDate: "",
  reference: "",
  description: "",
  category: "",
  paymentMethod: "Cash",
  memberId: "",
  churchId: "",
  branchId: "",
  amount: "",
  debitAccountId: "",
  creditAccountId: "",
};

const emptyRuleDraft = {
  id: null,
  ruleName: "",
  ruleType: "RECURRING_VOUCHER",
  matchValue: "",
  voucherType: "DONATION",
  descriptionTemplate: "",
  referenceTemplate: "",
  paymentMethod: "Cash",
  fixedAmount: "",
  debitAccountId: "",
  creditAccountId: "",
  recurrenceFrequency: "MONTHLY",
  nextRunDate: "",
  active: true,
  memberId: "",
  churchId: "",
  branchId: "",
};

function todayValue() {
  return new Date().toISOString().slice(0, 10);
}

function formatCurrency(amount) {
  return new Intl.NumberFormat("en-US", {
    style: "currency",
    currency: "USD",
    maximumFractionDigits: 0,
  }).format(Number(amount || 0));
}

function defaultAccountsForVoucher(accounts, voucherType) {
  if (voucherType === "EXPENSE") {
    return {
      debitAccountId: String(accounts.find((account) => account.code === "EXPENSE_OPERATIONS")?.id || ""),
      creditAccountId: String(accounts.find((account) => account.code === "ASSET_CASH")?.id || ""),
    };
  }

  return {
    debitAccountId: String(accounts.find((account) => account.code === "ASSET_CASH")?.id || ""),
    creditAccountId: String(accounts.find((account) => account.code === "INCOME_GENERAL_OFFERING")?.id || ""),
  };
}

function mapVoucherToDraft(voucher) {
  const debitEntry = voucher.entries.find((entry) => entry.side === "DEBIT");
  const creditEntry = voucher.entries.find((entry) => entry.side === "CREDIT");
  return {
    id: voucher.id,
    voucherType: voucher.voucherType,
    voucherDate: voucher.voucherDate,
    reference: voucher.reference || "",
    description: voucher.description || "",
    category: voucher.category || "",
    paymentMethod: voucher.paymentMethod || "Cash",
    memberId: voucher.member?.id ? String(voucher.member.id) : "",
    churchId: voucher.church?.id ? String(voucher.church.id) : "",
    branchId: voucher.branch?.id ? String(voucher.branch.id) : "",
    amount: String(voucher.totalAmount || ""),
    debitAccountId: debitEntry?.account?.id ? String(debitEntry.account.id) : "",
    creditAccountId: creditEntry?.account?.id ? String(creditEntry.account.id) : "",
  };
}

function mapRuleToDraft(rule) {
  return {
    id: rule.id,
    ruleName: rule.ruleName || "",
    ruleType: rule.ruleType,
    matchValue: rule.matchValue || "",
    voucherType: rule.voucherType,
    descriptionTemplate: rule.descriptionTemplate || "",
    referenceTemplate: rule.referenceTemplate || "",
    paymentMethod: rule.paymentMethod || "Cash",
    fixedAmount: rule.fixedAmount ? String(rule.fixedAmount) : "",
    debitAccountId: rule.debitAccount?.id ? String(rule.debitAccount.id) : "",
    creditAccountId: rule.creditAccount?.id ? String(rule.creditAccount.id) : "",
    recurrenceFrequency: rule.recurrenceFrequency || "MONTHLY",
    nextRunDate: rule.nextRunDate || todayValue(),
    active: Boolean(rule.active),
    memberId: rule.member?.id ? String(rule.member.id) : "",
    churchId: rule.church?.id ? String(rule.church.id) : "",
    branchId: rule.branch?.id ? String(rule.branch.id) : "",
  };
}

export default function Finance() {
  const [overview, setOverview] = useState(null);
  const [vouchers, setVouchers] = useState([]);
  const [accounts, setAccounts] = useState([]);
  const [rules, setRules] = useState([]);
  const [members, setMembers] = useState([]);
  const [churches, setChurches] = useState([]);
  const [branches, setBranches] = useState([]);
  const [voucherDraft, setVoucherDraft] = useState({ ...emptyVoucherDraft, voucherDate: todayValue() });
  const [ruleDraft, setRuleDraft] = useState({ ...emptyRuleDraft, nextRunDate: todayValue() });
  const [voucherModalOpen, setVoucherModalOpen] = useState(false);
  const [ruleModalOpen, setRuleModalOpen] = useState(false);
  const [savingVoucher, setSavingVoucher] = useState(false);
  const [savingRule, setSavingRule] = useState(false);
  const [error, setError] = useState("");

  const fetchFinance = async () => {
    const [overviewResponse, vouchersResponse, membersResponse, churchesResponse, branchesResponse] = await Promise.all([
      api.get("/finance/overview"),
      api.get("/finance/vouchers"),
      api.get("/members"),
      api.get("/hierarchy/churches"),
      api.get("/hierarchy/branches"),
    ]);
    setOverview(overviewResponse.data);
    setVouchers(vouchersResponse.data || []);
    setAccounts(overviewResponse.data?.accounts || []);
    setRules(overviewResponse.data?.automationRules || []);
    setMembers(membersResponse.data || []);
    setChurches(churchesResponse.data || []);
    setBranches(branchesResponse.data || []);
  };

  useEffect(() => {
    const load = async () => {
      try {
        await fetchFinance();
        setError("");
      } catch (requestError) {
        setError(requestError.response?.data?.message || "Finance data could not be loaded.");
      }
    };

    load();
  }, []);

  const summary = overview?.summary || {
    collectionTotal: 0,
    expenseTotal: 0,
    netMovement: 0,
    averageCollection: 0,
    voucherCount: 0,
    activeRuleCount: 0,
  };

  const monthlyTrend = overview?.monthlyTrend || [];
  const categoryBreakdown = overview?.categoryBreakdown || [];

  const filteredVoucherBranches = useMemo(() => {
    if (!voucherDraft.churchId) {
      return branches;
    }
    return branches.filter((branch) => String(branch.church?.id) === String(voucherDraft.churchId));
  }, [branches, voucherDraft.churchId]);

  const filteredRuleBranches = useMemo(() => {
    if (!ruleDraft.churchId) {
      return branches;
    }
    return branches.filter((branch) => String(branch.church?.id) === String(ruleDraft.churchId));
  }, [branches, ruleDraft.churchId]);

  const openCreateVoucher = () => {
    setVoucherDraft({
      ...emptyVoucherDraft,
      voucherDate: todayValue(),
      ...defaultAccountsForVoucher(accounts, "DONATION"),
    });
    setVoucherModalOpen(true);
  };

  const openEditVoucher = (voucher) => {
    setVoucherDraft(mapVoucherToDraft(voucher));
    setVoucherModalOpen(true);
  };

  const closeVoucherModal = () => {
    setVoucherDraft({ ...emptyVoucherDraft, voucherDate: todayValue() });
    setVoucherModalOpen(false);
    setSavingVoucher(false);
  };

  const openCreateRule = () => {
    setRuleDraft({
      ...emptyRuleDraft,
      nextRunDate: todayValue(),
      ...defaultAccountsForVoucher(accounts, "DONATION"),
    });
    setRuleModalOpen(true);
  };

  const openEditRule = (rule) => {
    setRuleDraft(mapRuleToDraft(rule));
    setRuleModalOpen(true);
  };

  const closeRuleModal = () => {
    setRuleDraft({ ...emptyRuleDraft, nextRunDate: todayValue() });
    setRuleModalOpen(false);
    setSavingRule(false);
  };

  const handleVoucherChange = (event) => {
    const { name, value } = event.target;
    setVoucherDraft((currentDraft) => {
      const nextDraft = {
        ...currentDraft,
        [name]: value,
        ...(name === "churchId" ? { branchId: "" } : {}),
      };
      if (name === "voucherType" && !currentDraft.id) {
        return {
          ...nextDraft,
          ...defaultAccountsForVoucher(accounts, value),
        };
      }
      return nextDraft;
    });
  };

  const handleRuleChange = (event) => {
    const { name, value, type, checked } = event.target;
    setRuleDraft((currentDraft) => ({
      ...currentDraft,
      [name]: type === "checkbox" ? checked : value,
      ...(name === "churchId" ? { branchId: "" } : {}),
    }));
  };

  const saveVoucher = async () => {
    if (!voucherDraft.amount || !voucherDraft.debitAccountId || !voucherDraft.creditAccountId) {
      setError("Voucher amount, debit account, and credit account are required.");
      return;
    }

    setSavingVoucher(true);
    try {
      const payload = {
        voucherType: voucherDraft.voucherType,
        voucherDate: voucherDraft.voucherDate,
        reference: voucherDraft.reference.trim() || null,
        description: voucherDraft.description.trim() || null,
        category: voucherDraft.category.trim() || null,
        paymentMethod: voucherDraft.paymentMethod.trim() || null,
        memberId: voucherDraft.memberId ? Number(voucherDraft.memberId) : null,
        churchId: voucherDraft.churchId ? Number(voucherDraft.churchId) : null,
        branchId: voucherDraft.branchId ? Number(voucherDraft.branchId) : null,
        entries: [
          {
            accountId: Number(voucherDraft.debitAccountId),
            side: "DEBIT",
            amount: Number(voucherDraft.amount),
            lineDescription: voucherDraft.description.trim() || voucherDraft.category.trim() || voucherDraft.voucherType,
          },
          {
            accountId: Number(voucherDraft.creditAccountId),
            side: "CREDIT",
            amount: Number(voucherDraft.amount),
            lineDescription: voucherDraft.reference.trim() || voucherDraft.category.trim() || voucherDraft.voucherType,
          },
        ],
      };

      if (voucherDraft.id) {
        await api.put(`/finance/vouchers/${voucherDraft.id}`, payload);
      } else {
        await api.post("/finance/vouchers", payload);
      }

      await fetchFinance();
      setError("");
      closeVoucherModal();
    } catch (requestError) {
      setSavingVoucher(false);
      setError(requestError.response?.data?.message || "Voucher could not be saved.");
    }
  };

  const deleteVoucher = async () => {
    if (!voucherDraft.id) {
      return;
    }

    setSavingVoucher(true);
    try {
      await api.delete(`/finance/vouchers/${voucherDraft.id}`);
      await fetchFinance();
      setError("");
      closeVoucherModal();
    } catch (requestError) {
      setSavingVoucher(false);
      setError(requestError.response?.data?.message || "Voucher could not be deleted.");
    }
  };

  const saveRule = async () => {
    if (!ruleDraft.ruleName.trim() || !ruleDraft.debitAccountId || !ruleDraft.creditAccountId) {
      setError("Rule name, debit account, and credit account are required.");
      return;
    }

    setSavingRule(true);
    try {
      const payload = {
        ruleName: ruleDraft.ruleName.trim(),
        ruleType: ruleDraft.ruleType,
        matchValue: ruleDraft.ruleType === "RECURRING_VOUCHER" ? null : ruleDraft.matchValue.trim() || "*",
        voucherType: ruleDraft.voucherType,
        descriptionTemplate: ruleDraft.descriptionTemplate.trim() || null,
        referenceTemplate: ruleDraft.referenceTemplate.trim() || null,
        paymentMethod: ruleDraft.paymentMethod.trim() || null,
        fixedAmount: ruleDraft.fixedAmount ? Number(ruleDraft.fixedAmount) : null,
        debitAccountId: Number(ruleDraft.debitAccountId),
        creditAccountId: Number(ruleDraft.creditAccountId),
        recurrenceFrequency: ruleDraft.ruleType === "RECURRING_VOUCHER" ? ruleDraft.recurrenceFrequency : null,
        nextRunDate: ruleDraft.ruleType === "RECURRING_VOUCHER" ? ruleDraft.nextRunDate : null,
        active: ruleDraft.active,
        memberId: ruleDraft.memberId ? Number(ruleDraft.memberId) : null,
        churchId: ruleDraft.churchId ? Number(ruleDraft.churchId) : null,
        branchId: ruleDraft.branchId ? Number(ruleDraft.branchId) : null,
      };

      if (ruleDraft.id) {
        await api.put(`/finance/automation-rules/${ruleDraft.id}`, payload);
      } else {
        await api.post("/finance/automation-rules", payload);
      }

      await fetchFinance();
      setError("");
      closeRuleModal();
    } catch (requestError) {
      setSavingRule(false);
      setError(requestError.response?.data?.message || "Automation rule could not be saved.");
    }
  };

  const deleteRule = async () => {
    if (!ruleDraft.id) {
      return;
    }

    setSavingRule(true);
    try {
      await api.delete(`/finance/automation-rules/${ruleDraft.id}`);
      await fetchFinance();
      setError("");
      closeRuleModal();
    } catch (requestError) {
      setSavingRule(false);
      setError(requestError.response?.data?.message || "Automation rule could not be deleted.");
    }
  };

  return (
    <div className="page-stack">
      <section className="skeuo-card page-banner">
        <div>
          <span className="eyebrow">Finance & collections</span>
          <h2>Operate the parish ledger through posted vouchers and live automation rules.</h2>
          <p>The finance workspace now runs directly on the backend voucher ledger instead of composing donations and expenses in the browser.</p>
        </div>
        <div className="button-row">
          <button type="button" className="button button--primary" onClick={openCreateVoucher}>
            New voucher
          </button>
          <button type="button" className="button button--secondary" onClick={openCreateRule}>
            New rule
          </button>
          <button type="button" className="button button--secondary" onClick={() => fetchFinance().catch(() => {})}>
            Refresh
          </button>
        </div>
      </section>

      {error ? <div className="inline-alert inset-panel">{error}</div> : null}

      <section className="metric-grid">
        <article className="skeuo-card">
          <span className="ui-label">Collection total</span>
          <strong className="metric-value">{formatCurrency(summary.collectionTotal)}</strong>
          <p>Posted donation vouchers in the live ledger.</p>
        </article>
        <article className="skeuo-card">
          <span className="ui-label">Expense total</span>
          <strong className="metric-value">{formatCurrency(summary.expenseTotal)}</strong>
          <p>Posted expense vouchers across the current scope.</p>
        </article>
        <article className="skeuo-card">
          <span className="ui-label">Net movement</span>
          <strong className="metric-value">{formatCurrency(summary.netMovement)}</strong>
          <p>Collections less expenses based on balanced ledger entries.</p>
        </article>
        <article className="skeuo-card">
          <span className="ui-label">Automation rules</span>
          <strong className="metric-value">{summary.activeRuleCount}</strong>
          <p>Recurring and mapping rules currently enabled.</p>
        </article>
      </section>

      <section className="analytics-grid">
        <article className="skeuo-card">
          <div className="section-header">
            <div>
              <span className="eyebrow">Ledger mix</span>
              <h2>Voucher breakdown</h2>
            </div>
            <IconArtwork name="offering-box" size={42} title="Ledger mix" />
          </div>
          <div className="chart-shell">
            <ResponsiveContainer width="100%" height={260}>
              <PieChart>
                <Pie data={categoryBreakdown} dataKey="amount" nameKey="category" innerRadius={50} outerRadius={84} paddingAngle={4}>
                  {categoryBreakdown.map((entry, index) => (
                    <Cell key={entry.category} fill={chartPalette[index % chartPalette.length]} />
                  ))}
                </Pie>
                <Tooltip
                  formatter={(value) => formatCurrency(value)}
                  contentStyle={{
                    background: "var(--card-bg)",
                    borderRadius: 16,
                    border: "1px solid var(--border-light)",
                    boxShadow: "6px 6px 16px var(--shadow)",
                  }}
                />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </article>

        <article className="skeuo-card">
          <div className="section-header">
            <div>
              <span className="eyebrow">Monthly movement</span>
              <h2>Collections versus expenses</h2>
            </div>
            <IconArtwork name="presentation-screen" size={42} title="Monthly movement" />
          </div>
          <div className="chart-shell">
            <ResponsiveContainer width="100%" height={260}>
              <BarChart data={monthlyTrend}>
                <XAxis dataKey="period" tickLine={false} axisLine={false} tick={{ fill: "var(--text-secondary)" }} />
                <YAxis tickLine={false} axisLine={false} tick={{ fill: "var(--text-secondary)" }} width={48} />
                <Tooltip
                  formatter={(value) => formatCurrency(value)}
                  contentStyle={{
                    background: "var(--card-bg)",
                    borderRadius: 16,
                    border: "1px solid var(--border-light)",
                    boxShadow: "6px 6px 16px var(--shadow)",
                  }}
                />
                <Bar dataKey="collections" fill="var(--primary)" radius={[10, 10, 4, 4]} />
                <Bar dataKey="expenses" fill="var(--accent)" radius={[10, 10, 4, 4]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </article>
      </section>

      <section className="skeuo-card">
        <div className="section-header">
          <div>
            <span className="eyebrow">Ledger vouchers</span>
            <h2>Posted entries</h2>
          </div>
          <div className="inset-panel compact-row">{summary.voucherCount} vouchers</div>
        </div>
        <div className="table-shell inset-panel">
          <table className="data-table">
            <thead>
              <tr>
                <th>Date</th>
                <th>Voucher</th>
                <th>Category</th>
                <th>Accounts</th>
                <th>Amount</th>
                <th>Scope</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {vouchers.length ? (
                vouchers.map((voucher) => {
                  const debitEntry = voucher.entries.find((entry) => entry.side === "DEBIT");
                  const creditEntry = voucher.entries.find((entry) => entry.side === "CREDIT");
                  return (
                    <tr key={voucher.id}>
                      <td>{new Date(voucher.voucherDate).toLocaleDateString()}</td>
                      <td>
                        <strong>{voucher.voucherNumber}</strong>
                        <div>{voucher.voucherType}</div>
                      </td>
                      <td>{voucher.category || voucher.description || "Uncategorized"}</td>
                      <td>{debitEntry?.account?.name || "Debit"} / {creditEntry?.account?.name || "Credit"}</td>
                      <td>{formatCurrency(voucher.totalAmount)}</td>
                      <td>{voucher.branch?.name || voucher.church?.name || voucher.member?.name || "Tenant-wide"}</td>
                      <td>
                        <button type="button" className="button button--ghost" onClick={() => openEditVoucher(voucher)}>
                          Edit
                        </button>
                      </td>
                    </tr>
                  );
                })
              ) : (
                <tr>
                  <td colSpan="7">No vouchers have been posted yet.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </section>

      <section className="skeuo-card">
        <div className="section-header">
          <div>
            <span className="eyebrow">Automation engine</span>
            <h2>Rules and recurring runs</h2>
          </div>
          <IconArtwork name="calendar" size={42} title="Automation engine" />
        </div>
        <div className="table-shell inset-panel">
          <table className="data-table">
            <thead>
              <tr>
                <th>Rule</th>
                <th>Type</th>
                <th>Match / Schedule</th>
                <th>Accounts</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {rules.length ? (
                rules.map((rule) => (
                  <tr key={rule.id}>
                    <td>
                      <strong>{rule.ruleName}</strong>
                      <div>{rule.voucherType}</div>
                    </td>
                    <td>{rule.ruleType}</td>
                    <td>{rule.ruleType === "RECURRING_VOUCHER" ? `${rule.recurrenceFrequency} • ${rule.nextRunDate}` : rule.matchValue}</td>
                    <td>{rule.debitAccount?.name} / {rule.creditAccount?.name}</td>
                    <td>
                      <StatusDot status={rule.active ? "Active" : "Inactive"} label={rule.active ? "Active" : "Inactive"} subtle />
                    </td>
                    <td>
                      <button type="button" className="button button--ghost" onClick={() => openEditRule(rule)}>
                        Edit
                      </button>
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan="6">No automation rules are configured yet.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </section>

      <Modal
        open={voucherModalOpen}
        onClose={closeVoucherModal}
        title={voucherDraft.id ? "Edit voucher" : "Create voucher"}
        description="Every finance save posts a balanced voucher into the backend ledger."
        actions={
          <>
            {voucherDraft.id ? (
              <button type="button" className="button button--ghost" onClick={deleteVoucher} disabled={savingVoucher}>
                Delete voucher
              </button>
            ) : null}
            <button type="button" className="button button--ghost" onClick={closeVoucherModal} disabled={savingVoucher}>
              Cancel
            </button>
            <button type="button" className="button button--primary" onClick={saveVoucher} disabled={savingVoucher}>
              {savingVoucher ? "Saving…" : "Save voucher"}
            </button>
          </>
        }
      >
        <div className="form-grid">
          <label>
            <span className="ui-label">Voucher type</span>
            <select className="input" name="voucherType" value={voucherDraft.voucherType} onChange={handleVoucherChange}>
              {voucherTypeOptions.map((option) => (
                <option key={option} value={option}>{option}</option>
              ))}
            </select>
          </label>
          <label>
            <span className="ui-label">Voucher date</span>
            <input className="input" type="date" name="voucherDate" value={voucherDraft.voucherDate} onChange={handleVoucherChange} />
          </label>
          <label>
            <span className="ui-label">Category</span>
            <input className="input" name="category" value={voucherDraft.category} onChange={handleVoucherChange} />
          </label>
          <label>
            <span className="ui-label">Payment method</span>
            <input className="input" name="paymentMethod" value={voucherDraft.paymentMethod} onChange={handleVoucherChange} />
          </label>
          <label>
            <span className="ui-label">Amount</span>
            <input className="input" type="number" min="0" step="0.01" name="amount" value={voucherDraft.amount} onChange={handleVoucherChange} />
          </label>
          <label>
            <span className="ui-label">Member</span>
            <select className="input" name="memberId" value={voucherDraft.memberId} onChange={handleVoucherChange}>
              <option value="">No member</option>
              {members.map((member) => (
                <option key={member.id} value={member.id}>{member.name}</option>
              ))}
            </select>
          </label>
          <label>
            <span className="ui-label">Church</span>
            <select className="input" name="churchId" value={voucherDraft.churchId} onChange={handleVoucherChange}>
              <option value="">Default church</option>
              {churches.map((church) => (
                <option key={church.id} value={church.id}>{church.name}</option>
              ))}
            </select>
          </label>
          <label>
            <span className="ui-label">Branch</span>
            <select className="input" name="branchId" value={voucherDraft.branchId} onChange={handleVoucherChange}>
              <option value="">Default branch</option>
              {filteredVoucherBranches.map((branch) => (
                <option key={branch.id} value={branch.id}>{branch.name}</option>
              ))}
            </select>
          </label>
          <label>
            <span className="ui-label">Debit account</span>
            <select className="input" name="debitAccountId" value={voucherDraft.debitAccountId} onChange={handleVoucherChange}>
              <option value="">Select debit</option>
              {accounts.map((account) => (
                <option key={account.id} value={account.id}>{account.code} • {account.name}</option>
              ))}
            </select>
          </label>
          <label>
            <span className="ui-label">Credit account</span>
            <select className="input" name="creditAccountId" value={voucherDraft.creditAccountId} onChange={handleVoucherChange}>
              <option value="">Select credit</option>
              {accounts.map((account) => (
                <option key={account.id} value={account.id}>{account.code} • {account.name}</option>
              ))}
            </select>
          </label>
          <label>
            <span className="ui-label">Reference</span>
            <input className="input" name="reference" value={voucherDraft.reference} onChange={handleVoucherChange} />
          </label>
          <label className="form-grid__full">
            <span className="ui-label">Description</span>
            <textarea className="input" name="description" value={voucherDraft.description} onChange={handleVoucherChange} rows="4" />
          </label>
        </div>
      </Modal>

      <Modal
        open={ruleModalOpen}
        onClose={closeRuleModal}
        title={ruleDraft.id ? "Edit automation rule" : "Create automation rule"}
        description="Rules map finance categories or generate recurring vouchers through the backend automation engine."
        actions={
          <>
            {ruleDraft.id ? (
              <button type="button" className="button button--ghost" onClick={deleteRule} disabled={savingRule}>
                Delete rule
              </button>
            ) : null}
            <button type="button" className="button button--ghost" onClick={closeRuleModal} disabled={savingRule}>
              Cancel
            </button>
            <button type="button" className="button button--primary" onClick={saveRule} disabled={savingRule}>
              {savingRule ? "Saving…" : "Save rule"}
            </button>
          </>
        }
      >
        <div className="form-grid">
          <label>
            <span className="ui-label">Rule name</span>
            <input className="input" name="ruleName" value={ruleDraft.ruleName} onChange={handleRuleChange} />
          </label>
          <label>
            <span className="ui-label">Rule type</span>
            <select className="input" name="ruleType" value={ruleDraft.ruleType} onChange={handleRuleChange}>
              {ruleTypeOptions.map((option) => (
                <option key={option} value={option}>{option}</option>
              ))}
            </select>
          </label>
          <label>
            <span className="ui-label">Voucher type</span>
            <select className="input" name="voucherType" value={ruleDraft.voucherType} onChange={handleRuleChange}>
              {voucherTypeOptions.map((option) => (
                <option key={option} value={option}>{option}</option>
              ))}
            </select>
          </label>
          {ruleDraft.ruleType !== "RECURRING_VOUCHER" ? (
            <label>
              <span className="ui-label">Match value</span>
              <input className="input" name="matchValue" value={ruleDraft.matchValue} onChange={handleRuleChange} placeholder="Use * for default" />
            </label>
          ) : (
            <label>
              <span className="ui-label">Fixed amount</span>
              <input className="input" type="number" min="0" step="0.01" name="fixedAmount" value={ruleDraft.fixedAmount} onChange={handleRuleChange} />
            </label>
          )}
          <label>
            <span className="ui-label">Debit account</span>
            <select className="input" name="debitAccountId" value={ruleDraft.debitAccountId} onChange={handleRuleChange}>
              <option value="">Select debit</option>
              {accounts.map((account) => (
                <option key={account.id} value={account.id}>{account.code} • {account.name}</option>
              ))}
            </select>
          </label>
          <label>
            <span className="ui-label">Credit account</span>
            <select className="input" name="creditAccountId" value={ruleDraft.creditAccountId} onChange={handleRuleChange}>
              <option value="">Select credit</option>
              {accounts.map((account) => (
                <option key={account.id} value={account.id}>{account.code} • {account.name}</option>
              ))}
            </select>
          </label>
          <label>
            <span className="ui-label">Payment method</span>
            <input className="input" name="paymentMethod" value={ruleDraft.paymentMethod} onChange={handleRuleChange} />
          </label>
          {ruleDraft.ruleType === "RECURRING_VOUCHER" ? (
            <>
              <label>
                <span className="ui-label">Frequency</span>
                <select className="input" name="recurrenceFrequency" value={ruleDraft.recurrenceFrequency} onChange={handleRuleChange}>
                  {recurrenceOptions.map((option) => (
                    <option key={option} value={option}>{option}</option>
                  ))}
                </select>
              </label>
              <label>
                <span className="ui-label">Next run</span>
                <input className="input" type="date" name="nextRunDate" value={ruleDraft.nextRunDate} onChange={handleRuleChange} />
              </label>
            </>
          ) : null}
          <label>
            <span className="ui-label">Church</span>
            <select className="input" name="churchId" value={ruleDraft.churchId} onChange={handleRuleChange}>
              <option value="">Default church</option>
              {churches.map((church) => (
                <option key={church.id} value={church.id}>{church.name}</option>
              ))}
            </select>
          </label>
          <label>
            <span className="ui-label">Branch</span>
            <select className="input" name="branchId" value={ruleDraft.branchId} onChange={handleRuleChange}>
              <option value="">Default branch</option>
              {filteredRuleBranches.map((branch) => (
                <option key={branch.id} value={branch.id}>{branch.name}</option>
              ))}
            </select>
          </label>
          <label>
            <span className="ui-label">Member</span>
            <select className="input" name="memberId" value={ruleDraft.memberId} onChange={handleRuleChange}>
              <option value="">No member</option>
              {members.map((member) => (
                <option key={member.id} value={member.id}>{member.name}</option>
              ))}
            </select>
          </label>
          <label className="toggle-row">
            <span>Active</span>
            <input type="checkbox" name="active" checked={ruleDraft.active} onChange={handleRuleChange} />
          </label>
          <label className="form-grid__full">
            <span className="ui-label">Description template</span>
            <input className="input" name="descriptionTemplate" value={ruleDraft.descriptionTemplate} onChange={handleRuleChange} />
          </label>
          <label className="form-grid__full">
            <span className="ui-label">Reference template</span>
            <input className="input" name="referenceTemplate" value={ruleDraft.referenceTemplate} onChange={handleRuleChange} />
          </label>
        </div>
      </Modal>
    </div>
  );
}

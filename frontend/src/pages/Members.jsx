import { useDeferredValue, useEffect, useMemo, useState } from "react";
import Modal from "../components/Modal";
import StatusDot from "../components/StatusDot";
import api from "../api/axios";
import { choirOptions, memberInitialState, memberRoleOptions, memberStatusOptions } from "../data/uiConfig";

function formatEnumLabel(value) {
  return value
    ?.replace("ROLE_", "")
    .replace(/_/g, " ")
    .toLowerCase()
    .replace(/\b\w/g, (character) => character.toUpperCase()) || "";
}

function normalizeMember(member) {
  return {
    ...member,
    roleLabel: formatEnumLabel(member.memberRole),
    statusLabel: formatEnumLabel(member.memberStatus),
  };
}

function toMemberPayload(draft) {
  return {
    name: draft.name.trim(),
    email: draft.email.trim() || null,
    phone: draft.phone.trim() || null,
    age: draft.age ? Number(draft.age) : null,
    gender: draft.gender.trim() || null,
    occupation: draft.occupation.trim() || null,
    choirName: draft.choirName || null,
    memberStatus: draft.memberStatus,
    memberRole: draft.memberRole,
    address: draft.address.trim() || null,
    familyId: null,
    churchId: draft.churchId ? Number(draft.churchId) : null,
    branchId: draft.branchId ? Number(draft.branchId) : null,
  };
}

export default function Members() {
  const [members, setMembers] = useState([]);
  const [churches, setChurches] = useState([]);
  const [branches, setBranches] = useState([]);
  const [search, setSearch] = useState("");
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [draft, setDraft] = useState(memberInitialState);
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  const deferredSearch = useDeferredValue(search);

  const fetchMembers = async () => {
    const response = await api.get("/members");
    setMembers((response.data || []).map(normalizeMember));
  };

  const fetchHierarchy = async () => {
    const [churchesResponse, branchesResponse] = await Promise.all([
      api.get("/hierarchy/churches"),
      api.get("/hierarchy/branches"),
    ]);
    setChurches(churchesResponse.data || []);
    setBranches(branchesResponse.data || []);
  };

  useEffect(() => {
    const load = async () => {
      try {
        await Promise.all([fetchMembers(), fetchHierarchy()]);
        setError("");
      } catch (requestError) {
        setError(requestError.response?.data?.message || "Member data could not be loaded.");
      }
    };

    load();
  }, []);

  const filteredMembers = members.filter((member) => {
    const target = deferredSearch.trim().toLowerCase();
    if (!target) {
      return true;
    }
    return [
      member.name,
      member.email,
      member.choirName,
      member.church?.name,
      member.branch?.name,
      member.roleLabel,
      member.statusLabel,
    ]
      .filter(Boolean)
      .some((value) => value.toLowerCase().includes(target));
  });

  const filteredBranches = useMemo(() => {
    if (!draft.churchId) {
      return branches;
    }
    return branches.filter((branch) => String(branch.church?.id) === String(draft.churchId));
  }, [branches, draft.churchId]);

  const openCreate = () => {
    setDraft(memberInitialState);
    setIsModalOpen(true);
  };

  const openEdit = (member) => {
    setDraft({
      id: member.id,
      name: member.name || "",
      email: member.email || "",
      phone: member.phone || "",
      age: member.age || "",
      gender: member.gender || "",
      occupation: member.occupation || "",
      choirName: member.choirName || "Parish Choir",
      memberStatus: member.memberStatus || "ACTIVE",
      memberRole: member.memberRole || "ROLE_MEMBER",
      address: member.address || "",
      churchId: member.church?.id ? String(member.church.id) : "",
      branchId: member.branch?.id ? String(member.branch.id) : "",
    });
    setIsModalOpen(true);
  };

  const closeModal = () => {
    setIsModalOpen(false);
    setDraft(memberInitialState);
    setSaving(false);
  };

  const handleChange = (event) => {
    const { name, value } = event.target;
    setDraft((currentDraft) => ({
      ...currentDraft,
      [name]: value,
      ...(name === "churchId" ? { branchId: "" } : {}),
    }));
  };

  const handleSave = async () => {
    if (!draft.name.trim()) {
      setError("Member name is required.");
      return;
    }

    setSaving(true);
    try {
      const payload = toMemberPayload(draft);
      const response = draft.id
        ? await api.put(`/members/${draft.id}`, payload)
        : await api.post("/members", payload);

      const normalizedMember = normalizeMember(response.data);
      setMembers((currentMembers) => {
        if (draft.id) {
          return currentMembers.map((member) => (member.id === draft.id ? normalizedMember : member));
        }
        return [normalizedMember, ...currentMembers];
      });
      setError("");
      closeModal();
    } catch (requestError) {
      setSaving(false);
      setError(requestError.response?.data?.message || "Member could not be saved.");
    }
  };

  const handleDelete = async () => {
    if (!draft.id) {
      return;
    }

    setSaving(true);
    try {
      await api.delete(`/members/${draft.id}`);
      setMembers((currentMembers) => currentMembers.filter((member) => member.id !== draft.id));
      setError("");
      closeModal();
    } catch (requestError) {
      setSaving(false);
      setError(requestError.response?.data?.message || "Member could not be deleted.");
    }
  };

  const activeMembers = members.filter((member) => member.memberStatus === "ACTIVE").length;
  const pendingMembers = members.filter((member) => member.memberStatus === "PENDING").length;
  const assignedChoirs = new Set(members.map((member) => member.choirName).filter(Boolean)).size;

  return (
    <div className="page-stack">
      <section className="skeuo-card page-banner">
        <div>
          <span className="eyebrow">Member registry</span>
          <h2>Search, create, and maintain the parish directory.</h2>
          <p>Every member record now comes from the live backend, including hierarchy placement and role assignment.</p>
        </div>
        <div className="button-row">
          <button type="button" className="button button--primary" onClick={openCreate}>
            Add member
          </button>
          <button type="button" className="button button--secondary" onClick={() => fetchMembers().catch(() => {})}>
            Refresh
          </button>
        </div>
      </section>

      {error ? <div className="inline-alert inset-panel">{error}</div> : null}

      <section className="metric-grid metric-grid--compact">
        <article className="skeuo-card">
          <span className="ui-label">Total members</span>
          <strong className="metric-value">{members.length}</strong>
          <p>Registered in the current tenant.</p>
        </article>
        <article className="skeuo-card">
          <span className="ui-label">Active members</span>
          <strong className="metric-value">{activeMembers}</strong>
          <p>Members marked active and ready for service.</p>
        </article>
        <article className="skeuo-card">
          <span className="ui-label">Pending care</span>
          <strong className="metric-value">{pendingMembers}</strong>
          <p>Members waiting on follow-up or approval.</p>
        </article>
        <article className="skeuo-card">
          <span className="ui-label">Choir groups</span>
          <strong className="metric-value">{assignedChoirs}</strong>
          <p>Distinct choir assignments currently in use.</p>
        </article>
      </section>

      <section className="skeuo-card">
        <div className="section-header">
          <div>
            <span className="eyebrow">Directory table</span>
            <h2>Search and update member records</h2>
          </div>
          <div className="toolbar-input">
            <label className="ui-label" htmlFor="member-search">
              Search
            </label>
            <input
              id="member-search"
              className="input"
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              placeholder="Name, choir, church, or status"
            />
          </div>
        </div>

        <div className="table-shell inset-panel">
          <table className="data-table">
            <thead>
              <tr>
                <th>Member</th>
                <th>Role</th>
                <th>Choir</th>
                <th>Church / Branch</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {filteredMembers.length ? (
                filteredMembers.map((member) => (
                  <tr key={member.id}>
                    <td>
                      <div className="table-person">
                        <div className="avatar-badge">
                          <span>{member.name.slice(0, 2).toUpperCase()}</span>
                        </div>
                        <div>
                          <strong>{member.name}</strong>
                          <small>{member.email || member.phone || "No contact details"}</small>
                        </div>
                      </div>
                    </td>
                    <td>
                      <span className="tag">{member.roleLabel}</span>
                    </td>
                    <td>
                      <div className="table-meta">
                        <strong>{member.choirName || "Unassigned"}</strong>
                        <small>{member.occupation || "No occupation recorded"}</small>
                      </div>
                    </td>
                    <td>
                      <div className="table-meta">
                        <strong>{member.church?.name || "No church"}</strong>
                        <small>{member.branch?.name || "No branch"}</small>
                      </div>
                    </td>
                    <td>
                      <StatusDot status={member.statusLabel} />
                    </td>
                    <td>
                      <button type="button" className="button button--ghost" onClick={() => openEdit(member)}>
                        Edit
                      </button>
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan="6">No members match the current search.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </section>

      <Modal
        open={isModalOpen}
        onClose={closeModal}
        title={draft.id ? "Edit member" : "Add member"}
        description="Member changes are saved directly to the backend registry."
        actions={
          <>
            {draft.id ? (
              <button type="button" className="button button--ghost" onClick={handleDelete} disabled={saving}>
                Delete member
              </button>
            ) : null}
            <button type="button" className="button button--ghost" onClick={closeModal} disabled={saving}>
              Cancel
            </button>
            <button type="button" className="button button--primary" onClick={handleSave} disabled={saving}>
              {saving ? "Saving…" : "Save member"}
            </button>
          </>
        }
      >
        <div className="form-grid">
          <label>
            <span className="ui-label">Full name</span>
            <input className="input" name="name" value={draft.name} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">Email</span>
            <input className="input" name="email" value={draft.email} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">Phone</span>
            <input className="input" name="phone" value={draft.phone} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">Age</span>
            <input className="input" type="number" min="0" name="age" value={draft.age} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">Gender</span>
            <input className="input" name="gender" value={draft.gender} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">Occupation</span>
            <input className="input" name="occupation" value={draft.occupation} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">Role</span>
            <select className="input" name="memberRole" value={draft.memberRole} onChange={handleChange}>
              {memberRoleOptions.map((role) => (
                <option key={role} value={role}>
                  {formatEnumLabel(role)}
                </option>
              ))}
            </select>
          </label>
          <label>
            <span className="ui-label">Status</span>
            <select className="input" name="memberStatus" value={draft.memberStatus} onChange={handleChange}>
              {memberStatusOptions.map((status) => (
                <option key={status} value={status}>
                  {formatEnumLabel(status)}
                </option>
              ))}
            </select>
          </label>
          <label>
            <span className="ui-label">Choir assignment</span>
            <select className="input" name="choirName" value={draft.choirName} onChange={handleChange}>
              {choirOptions.map((choir) => (
                <option key={choir} value={choir}>
                  {choir}
                </option>
              ))}
            </select>
          </label>
          <label>
            <span className="ui-label">Church</span>
            <select className="input" name="churchId" value={draft.churchId} onChange={handleChange}>
              <option value="">Default church</option>
              {churches.map((church) => (
                <option key={church.id} value={church.id}>
                  {church.name}
                </option>
              ))}
            </select>
          </label>
          <label>
            <span className="ui-label">Branch</span>
            <select className="input" name="branchId" value={draft.branchId} onChange={handleChange}>
              <option value="">Default branch</option>
              {filteredBranches.map((branch) => (
                <option key={branch.id} value={branch.id}>
                  {branch.name}
                </option>
              ))}
            </select>
          </label>
          <label>
            <span className="ui-label">Address</span>
            <input className="input" name="address" value={draft.address} onChange={handleChange} />
          </label>
        </div>
      </Modal>
    </div>
  );
}

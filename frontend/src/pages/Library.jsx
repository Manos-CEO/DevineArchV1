import { useDeferredValue, useEffect, useMemo, useState } from "react";
import Modal from "../components/Modal";
import IconArtwork from "../components/IconArtwork";
import api from "../api/axios";
import { librarySongInitialState } from "../data/uiConfig";

export default function Library() {
  const [songs, setSongs] = useState([]);
  const [source, setSource] = useState("All");
  const [search, setSearch] = useState("");
  const [selectedId, setSelectedId] = useState(null);
  const [draft, setDraft] = useState(librarySongInitialState);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const deferredSearch = useDeferredValue(search);

  useEffect(() => {
    const load = async () => {
      try {
        const response = await api.get("/library/songs");
        const nextSongs = response.data || [];
        setSongs(nextSongs);
        setSelectedId((currentSelectedId) => currentSelectedId ?? nextSongs[0]?.id ?? null);
        setError("");
      } catch (requestError) {
        setError(requestError.response?.data?.message || "Music library could not be loaded.");
      }
    };

    load();
  }, []);

  const fetchSongs = async () => {
    const response = await api.get("/library/songs");
    const nextSongs = response.data || [];
    setSongs(nextSongs);
    setSelectedId((currentSelectedId) => currentSelectedId ?? nextSongs[0]?.id ?? null);
  };

  const sources = useMemo(() => ["All", ...new Set(songs.map((song) => song.source).filter(Boolean))], [songs]);

  const filteredEntries = songs.filter((entry) => {
    const matchesSource = source === "All" || entry.source === source;
    const query = deferredSearch.trim().toLowerCase();
    const matchesQuery =
      !query ||
      [entry.number, entry.title, entry.source, entry.musicalKey, entry.tags]
        .filter(Boolean)
        .some((value) => value.toLowerCase().includes(query));

    return matchesSource && matchesQuery;
  });

  const selectedEntry = filteredEntries.find((entry) => entry.id === selectedId) ?? filteredEntries[0] ?? null;

  const closeModal = () => {
    setDraft(librarySongInitialState);
    setIsModalOpen(false);
    setSaving(false);
  };

  const openCreateModal = () => {
    setDraft(librarySongInitialState);
    setIsModalOpen(true);
  };

  const openEditModal = (song) => {
    setDraft({
      id: song.id,
      number: song.number || "",
      title: song.title || "",
      source: song.source || "NEH",
      musicalKey: song.musicalKey || "",
      tempo: song.tempo || "",
      meter: song.meter || "",
      tags: song.tags || "",
      lyrics: song.lyrics || "",
      audioUrl: song.audioUrl || "",
    });
    setIsModalOpen(true);
  };

  const handleChange = (event) => {
    const { name, value } = event.target;
    setDraft((currentDraft) => ({
      ...currentDraft,
      [name]: value,
    }));
  };

  const handleSave = async () => {
    if (!draft.number.trim() || !draft.title.trim() || !draft.lyrics.trim()) {
      setError("Song number, title, and lyrics are required.");
      return;
    }

    setSaving(true);
    try {
      const payload = {
        number: draft.number.trim(),
        title: draft.title.trim(),
        source: draft.source.trim(),
        musicalKey: draft.musicalKey.trim(),
        tempo: draft.tempo.trim(),
        meter: draft.meter.trim(),
        tags: draft.tags.trim() || null,
        lyrics: draft.lyrics.trim(),
        audioUrl: draft.audioUrl.trim() || null,
      };
      const response = draft.id
        ? await api.put(`/library/songs/${draft.id}`, payload)
        : await api.post("/library/songs", payload);
      const createdSong = response.data;
      setSongs((currentSongs) => {
        if (draft.id) {
          return currentSongs.map((song) => (song.id === draft.id ? createdSong : song));
        }
        return [createdSong, ...currentSongs];
      });
      setSelectedId(createdSong.id);
      setError("");
      closeModal();
    } catch (requestError) {
      setSaving(false);
      setError(requestError.response?.data?.message || "Song could not be saved.");
    }
  };

  const handleDelete = async () => {
    if (!draft.id) {
      return;
    }

    setSaving(true);
    try {
      await api.delete(`/library/songs/${draft.id}`);
      setSongs((currentSongs) => currentSongs.filter((song) => song.id !== draft.id));
      setSelectedId((currentSelectedId) => (currentSelectedId === draft.id ? null : currentSelectedId));
      setError("");
      closeModal();
    } catch (requestError) {
      setSaving(false);
      setError(requestError.response?.data?.message || "Song could not be deleted.");
    }
  };

  return (
    <div className="page-stack">
      <section className="skeuo-card page-banner">
        <div>
          <span className="eyebrow">Music library</span>
          <h2>Browse hymnals from the live library service.</h2>
          <p>Sources, lyrics, musical key, and rehearsal audio now come from stored library records.</p>
        </div>
        <div className="button-row">
          <button type="button" className="button button--secondary" onClick={() => fetchSongs().catch(() => {})}>
            Refresh library
          </button>
          <button type="button" className="button button--primary" onClick={openCreateModal}>
            Add song
          </button>
        </div>
      </section>

      {error ? <div className="inline-alert inset-panel">{error}</div> : null}

      <section className="library-layout">
        <article className="skeuo-card">
          <div className="section-header">
            <div>
              <span className="eyebrow">Sources</span>
              <h2>Filter the hymnals</h2>
            </div>
            <input
              className="input"
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              placeholder="Search hymn number or title"
            />
          </div>
          <div className="tab-row">
            {sources.map((tab) => (
              <button
                key={tab}
                type="button"
                className={`tab-button ${source === tab ? "is-active" : ""}`}
                onClick={() => setSource(tab)}
              >
                {tab}
              </button>
            ))}
          </div>
          <div className="stack-list">
            {filteredEntries.length ? (
              filteredEntries.map((entry) => (
                <button
                  key={entry.id}
                  type="button"
                  className={`library-item inset-panel ${selectedEntry?.id === entry.id ? "is-active" : ""}`}
                  onClick={() => setSelectedId(entry.id)}
                >
                  <span className="song-chip">{entry.number}</span>
                  <span className="library-item__copy">
                    <strong>{entry.title}</strong>
                    <small>
                      {entry.source} • {entry.musicalKey}
                    </small>
                  </span>
                </button>
              ))
            ) : (
              <div className="inset-panel">No songs match the current filter.</div>
            )}
          </div>
        </article>

        <article className="skeuo-card">
          {selectedEntry ? (
            <>
              <div className="section-header">
                <div>
                  <span className="eyebrow">{selectedEntry.source}</span>
                  <h2>{selectedEntry.title}</h2>
                </div>
                <div className="button-row">
                  <button type="button" className="button button--ghost" onClick={() => openEditModal(selectedEntry)}>
                    Edit
                  </button>
                  <IconArtwork name="music-note" size={52} title={selectedEntry.title} />
                </div>
              </div>
              <div className="detail-grid">
                <div className="inset-panel">
                  <span className="ui-label">Metadata</span>
                  <div className="definition-list">
                    <div>
                      <strong>Number</strong>
                      <span>{selectedEntry.number}</span>
                    </div>
                    <div>
                      <strong>Key</strong>
                      <span>{selectedEntry.musicalKey}</span>
                    </div>
                    <div>
                      <strong>Tempo</strong>
                      <span>{selectedEntry.tempo}</span>
                    </div>
                    <div>
                      <strong>Meter</strong>
                      <span>{selectedEntry.meter}</span>
                    </div>
                  </div>
                </div>
                <div className="inset-panel">
                  <span className="ui-label">Lyrics preview</span>
                  <pre className="lyrics-preview">{selectedEntry.lyrics}</pre>
                </div>
              </div>
              <div className="player-shell inset-panel">
                <div className="player-shell__header">
                  <div>
                    <span className="eyebrow">Rehearsal player</span>
                    <strong>{selectedEntry.audioUrl ? "Audio reference available" : "No audio reference linked"}</strong>
                  </div>
                </div>
                {selectedEntry.audioUrl ? (
                  <audio controls style={{ width: "100%" }}>
                    <source src={selectedEntry.audioUrl} />
                  </audio>
                ) : (
                  <div>No audio URL is stored for this library entry.</div>
                )}
              </div>
            </>
          ) : (
            <div className="inset-panel">No library entry is available yet.</div>
          )}
        </article>
      </section>

      <Modal
        open={isModalOpen}
        onClose={closeModal}
        title={draft.id ? "Edit library song" : "Add library song"}
        description="Create or update a hymn, psalter, or Tamil hymnal entry."
        actions={
          <>
            {draft.id ? (
              <button type="button" className="button button--ghost" onClick={handleDelete} disabled={saving}>
                Delete song
              </button>
            ) : null}
            <button type="button" className="button button--ghost" onClick={closeModal} disabled={saving}>
              Cancel
            </button>
            <button type="button" className="button button--primary" onClick={handleSave} disabled={saving}>
              {saving ? "Saving…" : "Save song"}
            </button>
          </>
        }
      >
        <div className="form-grid">
          <label>
            <span className="ui-label">Number</span>
            <input className="input" name="number" value={draft.number} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">Title</span>
            <input className="input" name="title" value={draft.title} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">Source</span>
            <input className="input" name="source" value={draft.source} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">Musical key</span>
            <input className="input" name="musicalKey" value={draft.musicalKey} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">Tempo</span>
            <input className="input" name="tempo" value={draft.tempo} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">Meter</span>
            <input className="input" name="meter" value={draft.meter} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">Tags</span>
            <input className="input" name="tags" value={draft.tags} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">Audio URL</span>
            <input className="input" name="audioUrl" value={draft.audioUrl} onChange={handleChange} />
          </label>
          <label className="form-grid__full">
            <span className="ui-label">Lyrics</span>
            <textarea className="input" name="lyrics" value={draft.lyrics} onChange={handleChange} rows="10" />
          </label>
        </div>
      </Modal>
    </div>
  );
}

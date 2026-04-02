import { useEffect, useState } from "react";
import IconArtwork from "../components/IconArtwork";
import Modal from "../components/Modal";
import api from "../api/axios";
import { photoInitialState } from "../data/uiConfig";

export default function Album() {
  const [photos, setPhotos] = useState([]);
  const [selected, setSelected] = useState(null);
  const [draft, setDraft] = useState(photoInitialState);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  const fetchPhotos = async () => {
    const response = await api.get("/photos");
    setPhotos(response.data || []);
  };

  useEffect(() => {
    const load = async () => {
      try {
        await fetchPhotos();
        setError("");
      } catch (requestError) {
        setError(requestError.response?.data?.message || "Photo album could not be loaded.");
      }
    };

    load();
  }, []);

  const closeCreateModal = () => {
    setDraft(photoInitialState);
    setIsModalOpen(false);
    setSaving(false);
  };

  const openCreateModal = () => {
    setDraft(photoInitialState);
    setIsModalOpen(true);
  };

  const openEditModal = (photo) => {
    setDraft({
      id: photo.id,
      title: photo.title || "",
      caption: photo.caption || "",
      tone: photo.tone || "sage",
      imageUrl: photo.imageUrl || "",
    });
    setSelected(null);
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
    if (!draft.title.trim() || !draft.imageUrl.trim()) {
      setError("Photo title and image URL are required.");
      return;
    }

    setSaving(true);
    try {
      const payload = {
        title: draft.title.trim(),
        caption: draft.caption.trim() || null,
        tone: draft.tone.trim(),
        imageUrl: draft.imageUrl.trim(),
      };
      const response = draft.id
        ? await api.put(`/photos/${draft.id}`, payload)
        : await api.post("/photos", payload);
      setPhotos((currentPhotos) => {
        if (draft.id) {
          return currentPhotos.map((photo) => (photo.id === draft.id ? response.data : photo));
        }
        return [response.data, ...currentPhotos];
      });
      setError("");
      closeCreateModal();
    } catch (requestError) {
      setSaving(false);
      setError(requestError.response?.data?.message || "Photo could not be saved.");
    }
  };

  const handleDelete = async () => {
    if (!draft.id) {
      return;
    }

    setSaving(true);
    try {
      await api.delete(`/photos/${draft.id}`);
      setPhotos((currentPhotos) => currentPhotos.filter((photo) => photo.id !== draft.id));
      setError("");
      closeCreateModal();
    } catch (requestError) {
      setSaving(false);
      setError(requestError.response?.data?.message || "Photo could not be deleted.");
    }
  };

  return (
    <div className="page-stack">
      <section className="skeuo-card page-banner">
        <div>
          <span className="eyebrow">Photo album</span>
          <h2>Worship memories loaded from the live media registry.</h2>
          <p>The album now renders stored photo entries instead of decorative placeholder cards.</p>
        </div>
        <div className="button-row">
          <button type="button" className="button button--secondary" onClick={() => fetchPhotos().catch(() => {})}>
            Refresh album
          </button>
          <button type="button" className="button button--primary" onClick={openCreateModal}>
            Add photo
          </button>
        </div>
      </section>

      {error ? <div className="inline-alert inset-panel">{error}</div> : null}

      <section className="skeuo-card">
        <div className="section-header">
          <div>
            <span className="eyebrow">Upload well</span>
            <h2>Register a new photo item</h2>
          </div>
          <IconArtwork name="photo-album" size={48} title="Album" />
        </div>
        <div className="upload-well inset-panel">
          <p>This release stores image metadata and URL references in the backend. Add a photo to populate the album.</p>
          <button type="button" className="button button--primary" onClick={openCreateModal}>
            Open photo form
          </button>
        </div>
      </section>

      <section className="album-masonry">
        {photos.length ? (
          photos.map((item, index) => (
            <button
              key={item.id}
              type="button"
              className={`album-card album-card--${item.tone}`}
              style={{
                minHeight: `${220 + (index % 3) * 50}px`,
                backgroundImage: `linear-gradient(180deg, rgba(0,0,0,0.12), rgba(0,0,0,0.42)), url(${item.imageUrl})`,
                backgroundSize: "cover",
                backgroundPosition: "center",
              }}
              onClick={() => setSelected(item)}
            >
              <div className="album-card__badge">
                <IconArtwork name="photo-album" size={40} title={item.title} />
              </div>
              <div className="album-card__copy">
                <h3>{item.title}</h3>
                <p>{item.caption || "No caption recorded."}</p>
              </div>
            </button>
          ))
        ) : (
          <div className="skeuo-card">No photos have been registered yet.</div>
        )}
      </section>

      <Modal
        open={Boolean(selected)}
        onClose={() => setSelected(null)}
        title={selected?.title || "Album preview"}
        description={selected?.caption}
        actions={
          selected ? (
            <>
              <button type="button" className="button button--ghost" onClick={() => setSelected(null)}>
                Close
              </button>
              <button type="button" className="button button--primary" onClick={() => openEditModal(selected)}>
                Edit photo
              </button>
            </>
          ) : null
        }
      >
        {selected ? (
          <div className="lightbox-preview" style={{ backgroundImage: `url(${selected.imageUrl})`, backgroundSize: "cover", backgroundPosition: "center" }}>
            <div className="lightbox-preview__icon">
              <IconArtwork name="photo-album" size={92} title={selected.title} />
            </div>
          </div>
        ) : null}
      </Modal>

      <Modal
        open={isModalOpen}
        onClose={closeCreateModal}
        title={draft.id ? "Edit photo" : "Add photo"}
        description="Provide a stored image URL and parish metadata."
        actions={
          <>
            {draft.id ? (
              <button type="button" className="button button--ghost" onClick={handleDelete} disabled={saving}>
                Delete photo
              </button>
            ) : null}
            <button type="button" className="button button--ghost" onClick={closeCreateModal} disabled={saving}>
              Cancel
            </button>
            <button type="button" className="button button--primary" onClick={handleSave} disabled={saving}>
              {saving ? "Saving…" : "Save photo"}
            </button>
          </>
        }
      >
        <div className="form-grid">
          <label>
            <span className="ui-label">Title</span>
            <input className="input" name="title" value={draft.title} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">Tone</span>
            <select className="input" name="tone" value={draft.tone} onChange={handleChange}>
              <option value="sage">Sage</option>
              <option value="blue">Blue</option>
              <option value="gold">Gold</option>
            </select>
          </label>
          <label className="form-grid__full">
            <span className="ui-label">Image URL</span>
            <input className="input" name="imageUrl" value={draft.imageUrl} onChange={handleChange} />
          </label>
          <label className="form-grid__full">
            <span className="ui-label">Caption</span>
            <textarea className="input" name="caption" value={draft.caption} onChange={handleChange} rows="4" />
          </label>
        </div>
      </Modal>
    </div>
  );
}

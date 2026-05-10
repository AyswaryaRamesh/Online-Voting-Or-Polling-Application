import React, { useState } from "react";
import { createPoll } from "../utils/api";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

function PollForm() {
  const [form, setForm] = useState({
    title: "",
    description: "",
    expiresAt: "",
    isPublic:true,
    allowAnonymous: false,
    options: ["", ""], // always start with 2
    allowedUsers: [""],
    createdBy: ""
  });

  const [errors, setErrors] = useState({});
  const navigate = useNavigate();
  const { user } = useAuth();

  const validate = () => {
    const errs = {};
    if (!form.title) errs.title = "Title is required";
    if (!form.expiresAt) errs.expiresAt = "Expiration date required";
    if (form.description.length > 500) errs.description = "Too long";
    if (form.options.length < 2 || form.options.some((o) => !o.trim()))
      errs.options = "At least 2 non-empty options required";
    if (!form.isPublic && (form.allowedUsers.length === 0 || form.allowedUsers.every(u => !u.trim())))
      errs.allowedUsers = "Private polls must specify allowed users";
    if (!form.createdBy && !user?.username) errs.createdBy = "Created by is required";

    setErrors(errs);
    return Object.keys(errs).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validate()) return;

    const formattedPoll = {
      title: form.title,
      description: form.description,
      expiresAt: form.expiresAt,
      public: form.isPublic,
      allowAnonymous: form.allowAnonymous,
      options: form.options.map((text) => ({ text: text.trim() })),
      allowedUsers: form.isPublic ? null : form.allowedUsers.map(u => u.trim()).filter(u => u),
      createdBy: form.createdBy || user?.username
    };

    console.log("Sending poll:", JSON.stringify(formattedPoll, null, 2));

    try {
      const poll = await createPoll(formattedPoll);
      setForm({
        title: "",
        description: "",
        expiresAt: "",
        isPublic: true,
        allowAnonymous: false,
        options: ["", ""],
        allowedUsers: [""],
        createdBy: ""
      });
      setErrors({});
      navigate(`/polls/${poll.id}`);
    } catch (err) {
      console.error("Failed to create poll:", err);
      alert(err.message);
    }
  };

  const updateOption = (i, val) => {
    const opts = [...form.options];
    opts[i] = val;
    setForm({ ...form, options: opts });
  };

  const updateUser = (i, val) => {
    const users = [...form.allowedUsers];
    users[i] = val;
    setForm({ ...form, allowedUsers: users });
  };

return (
<form className="poll-form" onSubmit={handleSubmit}>
  <h1>Create New Poll</h1>
  <label>
    Title* <br/><br/>
    <input
      data-testid="title-input"
      value={form.title}
      onChange={(e) => setForm({ ...form, title: e.target.value })}
    />
    {errors.title && <p data-testid="title-error">{errors.title}</p>}

  </label>

  <br/>

  <label>
    Description <br/><br/>
    <textarea
      data-testid="description-input"
      value={form.description}
      onChange={(e) => setForm({ ...form, description: e.target.value })}
    />
    {errors.description && (
      <p data-testid="description-error">{errors.description}</p>
    )}
  </label>

  <br/>

  <label>
    Created By* <br/><br/>
    <input
      data-testid="createdBy-input"
      value={form.createdBy || user?.username || ''}
      onChange={(e) => setForm({ ...form, createdBy: e.target.value })}
    />
    {errors.createdBy && <p data-testid="createdBy-error">{errors.createdBy}</p>}
  </label>

  <br/>

  <label>
    Expiration Date* <br/><br/>
    <input
      type="datetime-local"
      data-testid="expires-input"
      value={form.expiresAt}
      onChange={(e) => setForm({ ...form, expiresAt: e.target.value })}
    />
    {errors.expiresAt && (
      <p data-testid="expiresAt-error">{errors.expiresAt}</p>
    )}
  </label>
  <br/>

  <div className="checkBoxes">
  <p>Public Poll</p>
  <br/>
  <input
    type="checkbox"
    checked={form.isPublic}
    data-testid="isPublic-toggle"
    style={{width: '20px', height: '20px'}}
    onChange={(e) => {
      console.log('Checkbox clicked, new value:', e.target.checked);
      setForm({ ...form, isPublic: e.target.checked });
    }}
  />
  <br/><br/>

  <p>Allow Anonymous Voting</p>
  <br/>
  <input
    type="checkbox"
    checked={form.allowAnonymous}
    data-testid="allowAnonymous-toggle"
    style={{width: '20px', height: '20px'}}
    onChange={(e) =>
    setForm({ ...form, allowAnonymous: e.target.checked })}
  />
  <br/>
  <br/>
  </div>
  
  {!form.isPublic && (
    <div style={{background: '#fff3cd', border: '1px solid #ffeaa7', borderRadius: '8px', padding: '20px', margin: '20px 0'}}>
      <label>
        Allowed Users*<br/><br/>
        {form.allowedUsers.map((user, i) => (
          <input
            key={i}
            data-testid={`user-input-${i}`}
            value={user}
            placeholder="Enter username"
            onChange={(e) => updateUser(i, e.target.value)}
            style={{marginBottom: '10px'}}
          />
        ))}
        {errors.allowedUsers && (
          <p data-testid="allowedUsers-error">{errors.allowedUsers}</p>
        )}
      </label>
      <button
        type="button"
        data-testid="add-user"
        onClick={() => setForm({ ...form, allowedUsers: [...form.allowedUsers, ""] })}
      >
        Add User
      </button>
    </div>
  )}
  <br/>
  
  <label>
    Options*<br/><br/>
    {form.options.map((opt, i) => (
      <input
      key={i}
      data-testid={`option-input-${i}`}
      value={opt}
      onChange={(e) => updateOption(i, e.target.value)}
      />
    ))}
    {errors.options && <p data-testid="options-error">{errors.options}</p>}
  </label>
  <button
    type="button"
    data-testid="add-option"
    onClick={() => setForm({ ...form, options: [...form.options, ""] })}
  >
    Add Option
  </button>
  <br/>
  <button type="submit">Create Poll</button>
</form>
);
}

export default PollForm;

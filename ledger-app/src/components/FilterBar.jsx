const CATEGORIES = ['All', 'Food', 'Income', 'Utilities', 'Transport', 'Entertainment', 'Health', 'Shopping'];

export default function FilterBar({
  searchInput,
  onSearchChange,
  category,
  onCategoryChange,
  hidePending,
  onHidePendingChange,
}) {
  return (
    <div className="filter-bar">
      <div className="filter-bar__search">
        <svg className="filter-bar__search-icon" width="16" height="16" viewBox="0 0 16 16" fill="none">
          <circle cx="7" cy="7" r="5.25" stroke="currentColor" strokeWidth="1.5" />
          <path d="M11 11L14.5 14.5" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" />
        </svg>
        <input
          type="text"
          placeholder="Search description or merchant…"
          value={searchInput}
          onChange={(e) => onSearchChange(e.target.value)}
          aria-label="Search transactions"
        />
      </div>

      <div className="filter-bar__categories" role="group" aria-label="Filter by category">
        {CATEGORIES.map((c) => (
          <button
            key={c}
            className={`chip ${category === c ? 'chip--active' : ''}`}
            onClick={() => onCategoryChange(c)}
            type="button"
          >
            {c}
          </button>
        ))}
      </div>

      <label className="filter-bar__toggle">
        <input
          type="checkbox"
          checked={hidePending}
          onChange={(e) => onHidePendingChange(e.target.checked)}
        />
        <span className="filter-bar__toggle-track" aria-hidden="true">
          <span className="filter-bar__toggle-thumb" />
        </span>
        Hide pending
      </label>
    </div>
  );
}

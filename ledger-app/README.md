# Checking Account Ledger

A responsive transaction ledger: fetches mock transactions on mount, filters
by category, hides pending items on demand, opens a detail panel per
transaction, and lets you dispute a charge (updates status instantly in
local state).

## Run it

```bash
npm install
npm run dev
```

Then open the printed local URL (typically `http://localhost:5173`).

## What satisfies each requirement

- **Fetch on mount**: `App.jsx` calls `fetch('/mock-transactions.json')` inside
  a `useEffect` with an empty dependency array — runs once when the component
  mounts, mirroring how you'd call a real API endpoint.
- **Filter by category**: chip buttons in `FilterBar.jsx`; filtering logic
  lives in a `useMemo` in `App.jsx` so it only recomputes when a real input
  changes, not on every render.
- **Hide Pending toggle**: a controlled checkbox styled as a switch; folded
  into the same `useMemo` filter pipeline.
- **Click a row → detail panel**: `DetailPanel.jsx` slides in from the right
  with full metadata (merchant, card, location, reference ID).
- **Dispute Charge**: updates the transaction's `status` to `"Disputed"` in
  React state immediately — no network call, as specified. The button
  disables itself once a charge is already disputed.
- **Custom debounce hook**: `src/hooks/useDebounce.js`. The search input
  itself is uncontrolled-feeling (updates instantly on every keystroke), but
  the actual filtering only reacts to the debounced value 300ms after you
  stop typing — so a fast typist filtering a large list doesn't cause a
  re-filter on every keystroke.
- **Visual separation of Pending / Settled / Disputed**: each row gets a
  colored left-edge indicator by status, and the status itself renders as an
  "ink stamp" (dashed for Pending, solid for Settled, rotated red for
  Disputed) rather than a generic pill — see `StatusStamp.jsx`.

## Project layout

```
src/
├── main.jsx              # React root
├── App.jsx               # fetch on mount, filter state, dispute logic
├── index.css             # design system (see below)
├── hooks/
│   └── useDebounce.js     # generic debounce hook
├── components/
│   ├── FilterBar.jsx      # search + category chips + hide-pending toggle
│   ├── TransactionTable.jsx
│   ├── StatusStamp.jsx    # the ink-stamp status indicator
│   └── DetailPanel.jsx    # slide-in metadata panel + dispute button
public/
└── mock-transactions.json # the "endpoint" fetched on mount
```

## Design notes

Styled as a paper ledger/bank-statement rather than a generic admin
dashboard: a serif statement header (Lora), tabular monospace figures for
every date and amount (IBM Plex Mono — real financial tables always use a
monospace or tabular-figure font so digits align vertically), and status
shown as literal ink stamps instead of colored badges.

## Why fetch from `public/`, not `import`

`mock-transactions.json` lives in `public/` and is fetched with `fetch()`
rather than `import`-ed directly, deliberately mirroring how you'd call a
real backend endpoint — swapping in a real API later means changing one URL
string, not the data-loading approach.

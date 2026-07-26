import { useEffect, useMemo, useState } from 'react';
import { useDebounce } from './hooks/useDebounce.js';
import FilterBar from './components/FilterBar.jsx';
import TransactionTable from './components/TransactionTable.jsx';
import DetailPanel from './components/DetailPanel.jsx';

export default function App() {
  const [transactions, setTransactions] = useState([]);
  const [loadState, setLoadState] = useState('loading'); // 'loading' | 'ready' | 'error'

  const [searchInput, setSearchInput] = useState('');
  const debouncedSearch = useDebounce(searchInput, 300);

  const [category, setCategory] = useState('All');
  const [hidePending, setHidePending] = useState(false);
  const [selectedId, setSelectedId] = useState(null);

  // Initialize the ledger by fetching mock transactions on mount.
  useEffect(() => {
    let cancelled = false;

    fetch('/mock-transactions.json')
      .then((res) => {
        if (!res.ok) throw new Error(`Request failed: ${res.status}`);
        return res.json();
      })
      .then((data) => {
        if (!cancelled) {
          setTransactions(data);
          setLoadState('ready');
        }
      })
      .catch(() => {
        if (!cancelled) setLoadState('error');
      });

    return () => {
      cancelled = true;
    };
  }, []);

  const filtered = useMemo(() => {
    const query = debouncedSearch.trim().toLowerCase();

    return transactions
      .filter((t) => (category === 'All' ? true : t.category === category))
      .filter((t) => (hidePending ? t.status !== 'Pending' : true))
      .filter((t) =>
        query === ''
          ? true
          : t.description.toLowerCase().includes(query) || t.merchant.toLowerCase().includes(query)
      );
  }, [transactions, category, hidePending, debouncedSearch]);

  const selectedTransaction = transactions.find((t) => t.id === selectedId) ?? null;

  function handleDispute(id) {
    setTransactions((prev) =>
      prev.map((t) => (t.id === id ? { ...t, status: 'Disputed' } : t))
    );
  }

  const pendingCount = transactions.filter((t) => t.status === 'Pending').length;
  const settledCount = transactions.filter((t) => t.status === 'Settled').length;
  const disputedCount = transactions.filter((t) => t.status === 'Disputed').length;

  return (
    <div className="page">
      <header className="statement-header">
        <div>
          <p className="statement-header__eyebrow">Ledger Bank N.A. — Checking •• 0451</p>
          <h1 className="statement-header__title">Transaction Ledger</h1>
        </div>
        <div className="statement-header__counts">
          <div className="count count--pending">
            <span className="count__number">{pendingCount}</span>
            <span className="count__label">Pending</span>
          </div>
          <div className="count count--settled">
            <span className="count__number">{settledCount}</span>
            <span className="count__label">Settled</span>
          </div>
          <div className="count count--disputed">
            <span className="count__number">{disputedCount}</span>
            <span className="count__label">Disputed</span>
          </div>
        </div>
      </header>

      <FilterBar
        searchInput={searchInput}
        onSearchChange={setSearchInput}
        category={category}
        onCategoryChange={setCategory}
        hidePending={hidePending}
        onHidePendingChange={setHidePending}
      />

      <main className="ledger-surface">
        {loadState === 'loading' && <p className="status-message">Loading your transactions…</p>}
        {loadState === 'error' && (
          <p className="status-message status-message--error">
            Couldn't load transactions. Check your connection and refresh.
          </p>
        )}
        {loadState === 'ready' && (
          <TransactionTable
            transactions={filtered}
            selectedId={selectedId}
            onSelect={setSelectedId}
          />
        )}
      </main>

      <DetailPanel
        transaction={selectedTransaction}
        onClose={() => setSelectedId(null)}
        onDispute={handleDispute}
      />
    </div>
  );
}

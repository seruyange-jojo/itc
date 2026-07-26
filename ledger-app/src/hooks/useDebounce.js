import { useEffect, useState } from 'react';

/**
 * Returns a debounced copy of `value` that only updates after `delayMs` of
 * no further changes. Typing in the search bar updates local state on every
 * keystroke (so the input feels instant), but the *filtering* logic only
 * reacts to the debounced value — so we don't re-filter a few hundred rows
 * on every single keystroke, only once the user pauses.
 */
export function useDebounce(value, delayMs = 300) {
  const [debounced, setDebounced] = useState(value);

  useEffect(() => {
    const timer = setTimeout(() => setDebounced(value), delayMs);
    // Cleanup: if `value` changes again before delayMs elapses, cancel the
    // pending update. This is what makes it a debounce rather than a plain
    // delay — only the LAST keystroke in a burst actually fires.
    return () => clearTimeout(timer);
  }, [value, delayMs]);

  return debounced;
}

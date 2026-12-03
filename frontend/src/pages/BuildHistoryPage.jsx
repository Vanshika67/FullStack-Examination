import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  ArrowRight,
  ExternalLink,
  RefreshCw,
  Search,
  Hammer,
} from 'lucide-react';
import { useStoreForge } from '../context/StoreForgeContext';
import { formatModuleLabel } from '../constants/modulesCatalog';
import { getApiErrorMessage } from '../api/storeforgeApi';
import ApiErrorBanner from '../components/ApiErrorBanner';
import StatusBadge from '../components/StatusBadge';

export default function BuildHistoryPage() {
  const navigate = useNavigate();
  const { builds, refreshBuildInHistory } = useStoreForge();

  const [lookupId, setLookupId] = useState('');
  const [lookingUp, setLookingUp] = useState(false);
  const [refreshingAll, setRefreshingAll] = useState(false);
  const [error, setError] = useState(null);

  async function handleLookupBuild(event) {
    event.preventDefault();
    const trimmed = lookupId.trim();
    if (!trimmed) return;

    setLookingUp(true);
    setError(null);
    try {
      const found = await refreshBuildInHistory(trimmed);
      if (!found || found.id === undefined) {
        throw new Error(`Build #${trimmed} was not found.`);
      }
      navigate(`/builds/${found.id}`);
    } catch (err) {
      const message = await getApiErrorMessage(err);
      setError(message);
    } finally {
      setLookingUp(false);
    }
  }

  async function handleRefreshAll() {
    if (builds.length === 0) return;
    setRefreshingAll(true);
    setError(null);
    try {
      const results = await Promise.allSettled(
        builds.map((b) => refreshBuildInHistory(b.id))
      );
      const firstRejected = results.find((r) => r.status === 'rejected');
      if (firstRejected) {
        const message = await getApiErrorMessage(firstRejected.reason);
        setError(message);
      }
    } finally {
      setRefreshingAll(false);
    }
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-slate-900">
            Build History
          </h1>
          <p className="mt-1 text-sm text-slate-600">
            Track previously created StoreForge builds, inspect their status, or open them to download the ZIP.
          </p>
        </div>

        <div className="flex flex-wrap gap-2.5">
          {builds.length > 0 && (
            <button
              type="button"
              onClick={handleRefreshAll}
              disabled={refreshingAll}
              className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3.5 py-2 text-xs font-semibold text-slate-700 shadow-xs transition hover:bg-slate-50 disabled:opacity-60"
            >
              <RefreshCw
                className={`h-3.5 w-3.5 ${refreshingAll ? 'animate-spin' : ''}`}
              />
              {refreshingAll ? 'Refreshing...' : 'Refresh Statuses'}
            </button>
          )}
          <Link
            to="/modules"
            className="inline-flex items-center gap-1.5 rounded-xl bg-indigo-600 px-4 py-2 text-xs font-semibold text-white shadow-xs transition hover:bg-indigo-700"
          >
            <Hammer className="h-3.5 w-3.5" />
            New Build
          </Link>
        </div>
      </div>

      {/* Look up existing Build ID via GET /api/builds/{id} */}
      <form
        onSubmit={handleLookupBuild}
        className="flex flex-col gap-3 rounded-2xl border border-slate-200 bg-white p-4 shadow-xs sm:flex-row sm:items-center"
      >
        <div className="relative flex-1">
          <Search className="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
          <input
            type="text"
            value={lookupId}
            onChange={(e) => setLookupId(e.target.value)}
            placeholder="Load existing build by Build ID (e.g. 1)"
            className="w-full rounded-xl border border-slate-200 bg-slate-50 py-2 pl-10 pr-4 text-sm text-slate-900 placeholder:text-slate-400 focus:border-indigo-500 focus:bg-white focus:outline-none focus:ring-2 focus:ring-indigo-500/20"
          />
        </div>
        <button
          type="submit"
          disabled={!lookupId.trim() || lookingUp}
          className="inline-flex items-center justify-center gap-2 rounded-xl bg-slate-900 px-4 py-2 text-sm font-semibold text-white transition hover:bg-slate-800 disabled:cursor-not-allowed disabled:bg-slate-300"
        >
          {lookingUp ? 'Fetching...' : 'Load Build'}
          <ArrowRight className="h-4 w-4" />
        </button>
      </form>

      {error && (
        <ApiErrorBanner title="Failed to Load Build" message={error} />
      )}

      {/* History List */}
      {builds.length === 0 ? (
        <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-10 text-center">
          <p className="text-sm font-semibold text-slate-800">No builds recorded yet</p>
          <p className="mt-1 text-xs text-slate-500">
            Create a new storefront build or load an existing Build ID above.
          </p>
          <Link
            to="/modules"
            className="mt-4 inline-flex items-center gap-1.5 rounded-xl bg-indigo-600 px-4 py-2 text-xs font-semibold text-white hover:bg-indigo-700"
          >
            Start Building
            <ArrowRight className="h-3.5 w-3.5" />
          </Link>
        </div>
      ) : (
        <>
          {/* Desktop Table */}
          <div className="hidden overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-xs md:block">
            <table className="min-w-full divide-y divide-slate-200 text-left">
              <thead className="bg-slate-50">
                <tr>
                  <th className="px-5 py-3.5 text-xs font-semibold uppercase tracking-wider text-slate-500">
                    Build ID
                  </th>
                  <th className="px-5 py-3.5 text-xs font-semibold uppercase tracking-wider text-slate-500">
                    Project Name
                  </th>
                  <th className="px-5 py-3.5 text-xs font-semibold uppercase tracking-wider text-slate-500">
                    Selected Modules
                  </th>
                  <th className="px-5 py-3.5 text-xs font-semibold uppercase tracking-wider text-slate-500">
                    Status
                  </th>
                  <th className="px-5 py-3.5 text-xs font-semibold uppercase tracking-wider text-slate-500">
                    Date
                  </th>
                  <th className="px-5 py-3.5 text-right text-xs font-semibold uppercase tracking-wider text-slate-500">
                    Action
                  </th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 text-sm">
                {builds.map((build) => (
                  <tr key={build.id} className="hover:bg-slate-50/70">
                    <td className="whitespace-nowrap px-5 py-4 font-mono text-xs font-semibold text-slate-700">
                      #{build.id}
                    </td>
                    <td className="whitespace-nowrap px-5 py-4 font-semibold text-slate-900">
                      {build.projectName}
                    </td>
                    <td className="px-5 py-4">
                      <div className="flex flex-wrap gap-1">
                        {(build.selectedModules || []).map((modId) => (
                          <span
                            key={modId}
                            className="rounded-md bg-indigo-50 px-2 py-0.5 text-[11px] font-medium text-indigo-700"
                          >
                            {formatModuleLabel(modId)}
                          </span>
                        ))}
                      </div>
                    </td>
                    <td className="whitespace-nowrap px-5 py-4">
                      <StatusBadge status={build.status} />
                    </td>
                    <td className="whitespace-nowrap px-5 py-4 text-xs text-slate-500">
                      {build.createdAt
                        ? new Date(build.createdAt).toLocaleString()
                        : '—'}
                    </td>
                    <td className="whitespace-nowrap px-5 py-4 text-right">
                      <Link
                        to={`/builds/${build.id}`}
                        className="inline-flex items-center gap-1 rounded-lg border border-slate-200 bg-white px-3 py-1.5 text-xs font-semibold text-indigo-600 transition hover:border-indigo-300 hover:bg-indigo-50"
                      >
                        Open
                        <ExternalLink className="h-3 w-3" />
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {/* Mobile Cards */}
          <div className="space-y-3 md:hidden">
            {builds.map((build) => (
              <Link
                key={build.id}
                to={`/builds/${build.id}`}
                className="block rounded-2xl border border-slate-200 bg-white p-4 shadow-xs"
              >
                <div className="flex items-start justify-between gap-2">
                  <div>
                    <span className="font-mono text-xs text-slate-500">
                      Build #{build.id}
                    </span>
                    <h3 className="text-base font-semibold text-slate-900">
                      {build.projectName}
                    </h3>
                  </div>
                  <StatusBadge status={build.status} />
                </div>

                <div className="mt-3 flex flex-wrap gap-1.5">
                  {(build.selectedModules || []).map((modId) => (
                    <span
                      key={modId}
                      className="rounded-md bg-indigo-50 px-2 py-0.5 text-[11px] font-medium text-indigo-700"
                    >
                      {formatModuleLabel(modId)}
                    </span>
                  ))}
                </div>

                <p className="mt-3 text-xs text-slate-500">
                  {build.createdAt
                    ? new Date(build.createdAt).toLocaleString()
                    : '—'}
                </p>
              </Link>
            ))}
          </div>
        </>
      )}
    </div>
  );
}

import { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import {
  ArrowLeft,
  CheckCircle2,
  Download,
  Loader2,
  Play,
  RefreshCw,
} from 'lucide-react';
import {
  downloadBuildZip,
  generateBuild,
  getApiErrorMessage,
  getBuildById,
} from '../api/storeforgeApi';
import { useStoreForge } from '../context/StoreForgeContext';
import { formatModuleLabel } from '../constants/modulesCatalog';
import ApiErrorBanner from '../components/ApiErrorBanner';
import LoadingSpinner from '../components/LoadingSpinner';
import StatusBadge, {
  isBuildCompleted,
  isBuildGenerating,
} from '../components/StatusBadge';

export default function BuildGenerationPage() {
  const { id } = useParams();
  const { recordBuild } = useStoreForge();

  const [build, setBuild] = useState(null);
  const [loading, setLoading] = useState(true);
  const [generating, setGenerating] = useState(false);
  const [downloading, setDownloading] = useState(false);
  const [error, setError] = useState(null);
  const [actionMessage, setActionMessage] = useState(null);

  const loadBuild = useCallback(
    async ({ silent = false } = {}) => {
      if (!silent) {
        setLoading(true);
      }
      setError(null);
      try {
        const fetched = await getBuildById(id);
        setBuild(fetched);
        recordBuild(fetched);
      } catch (err) {
        const message = await getApiErrorMessage(err);
        setError(message);
      } finally {
        if (!silent) {
          setLoading(false);
        }
      }
    },
    [id, recordBuild]
  );

  useEffect(() => {
    loadBuild();
  }, [loadBuild]);

  // Poll automatically while backend reports GENERATING / IN_PROGRESS
  useEffect(() => {
    if (!build || !isBuildGenerating(build.status)) {
      return undefined;
    }

    const timer = setInterval(() => {
      loadBuild({ silent: true });
    }, 2500);

    return () => clearInterval(timer);
  }, [build, loadBuild]);

  async function handleGenerateProject() {
    setGenerating(true);
    setError(null);
    setActionMessage(null);
    try {
      const updated = await generateBuild(id);
      if (updated && updated.id !== undefined) {
        const merged = {
          ...build,
          ...updated,
          projectName: updated.projectName ?? build?.projectName ?? `Build #${id}`,
          selectedModules: updated.selectedModules ?? build?.selectedModules ?? [],
        };
        setBuild(merged);
        recordBuild(merged);
      } else {
        await loadBuild({ silent: true });
      }
      setActionMessage('Project generation triggered successfully.');
    } catch (err) {
      const message = await getApiErrorMessage(err);
      setError(message);
    } finally {
      setGenerating(false);
    }
  }

  async function handleDownloadZip() {
    if (!build || !isBuildCompleted(build.status)) return;

    setDownloading(true);
    setError(null);
    setActionMessage(null);
    try {
      const filename = await downloadBuildZip(id, build.projectName);
      setActionMessage(`Downloaded ${filename}`);
    } catch (err) {
      const message = await getApiErrorMessage(err);
      setError(message);
    } finally {
      setDownloading(false);
    }
  }

  const completed = build ? isBuildCompleted(build.status) : false;
  const currentlyGenerating = generating || (build ? isBuildGenerating(build.status) : false);

  return (
    <div className="mx-auto max-w-3xl space-y-6">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <Link
            to="/history"
            className="inline-flex items-center gap-1.5 text-xs font-semibold text-indigo-600 hover:text-indigo-700"
          >
            <ArrowLeft className="h-3.5 w-3.5" />
            Back to Build History
          </Link>
          <h1 className="mt-1.5 text-2xl font-bold tracking-tight text-slate-900">
            Build Generation
          </h1>
          <p className="text-sm text-slate-600">
            Generate your Spring Boot storefront project and download the ZIP archive once complete.
          </p>
        </div>

        <button
          type="button"
          onClick={() => loadBuild()}
          disabled={loading}
          className="inline-flex items-center justify-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3.5 py-2 text-xs font-semibold text-slate-700 shadow-xs transition hover:bg-slate-50 disabled:opacity-60"
        >
          <RefreshCw className={`h-3.5 w-3.5 ${loading ? 'animate-spin' : ''}`} />
          Refresh Status
        </button>
      </div>

      {error && (
        <ApiErrorBanner
          title="Build API Error"
          message={error}
          onRetry={() => loadBuild()}
          retrying={loading}
        />
      )}

      {actionMessage && (
        <div className="flex items-center gap-2 rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm font-medium text-emerald-800">
          <CheckCircle2 className="h-4 w-4 shrink-0 text-emerald-600" />
          <span>{actionMessage}</span>
        </div>
      )}

      {loading && !build ? (
        <div className="rounded-2xl border border-slate-200 bg-white p-10 shadow-xs">
          <LoadingSpinner label={`Loading build #${id}...`} size="lg" />
        </div>
      ) : build ? (
        <div className="space-y-6 rounded-2xl border border-slate-200 bg-white p-6 shadow-xs">
          {/* Build Header */}
          <div className="flex flex-col gap-4 border-b border-slate-100 pb-5 sm:flex-row sm:items-start sm:justify-between">
            <div>
              <span className="font-mono text-xs font-medium text-slate-400">
                BUILD ID: #{build.id}
              </span>
              <h2 className="mt-1 text-xl font-bold text-slate-900">
                {build.projectName || `Build #${build.id}`}
              </h2>
              {build.createdAt && (
                <p className="mt-1 text-xs text-slate-500">
                  Created: {new Date(build.createdAt).toLocaleString()}
                </p>
              )}
            </div>

            <div className="flex flex-col items-start gap-1 sm:items-end">
              <span className="text-[11px] font-semibold uppercase tracking-wider text-slate-400">
                Generation Status
              </span>
              <StatusBadge status={build.status} />
            </div>
          </div>

          {/* Selected Modules */}
          <div>
            <h3 className="text-sm font-semibold text-slate-900">
              Selected Modules ({build.selectedModules?.length || 0})
            </h3>
            {build.selectedModules?.length > 0 ? (
              <div className="mt-2.5 flex flex-wrap gap-2">
                {build.selectedModules.map((modId) => (
                  <span
                    key={modId}
                    className="inline-flex items-center gap-1.5 rounded-lg border border-indigo-200 bg-indigo-50 px-3 py-1.5 text-xs font-semibold text-indigo-700"
                  >
                    {formatModuleLabel(modId)}
                    <span className="font-mono text-[10px] text-indigo-500">
                      ({modId})
                    </span>
                  </span>
                ))}
              </div>
            ) : (
              <p className="mt-2 text-sm text-slate-500">No modules recorded.</p>
            )}
          </div>

          {/* Actions */}
          <div className="flex flex-col gap-3 border-t border-slate-100 pt-5 sm:flex-row sm:items-center sm:justify-between">
            <div className="flex flex-wrap gap-3">
              <button
                type="button"
                onClick={handleGenerateProject}
                disabled={currentlyGenerating || completed}
                className="inline-flex items-center justify-center gap-2 rounded-xl bg-indigo-600 px-5 py-2.5 text-sm font-semibold text-white shadow-xs transition hover:bg-indigo-700 disabled:cursor-not-allowed disabled:bg-slate-200 disabled:text-slate-500"
              >
                {currentlyGenerating ? (
                  <>
                    <Loader2 className="h-4 w-4 animate-spin" />
                    Generating Project...
                  </>
                ) : (
                  <>
                    <Play className="h-4 w-4" />
                    {completed ? 'Project Generated' : 'Generate Project'}
                  </>
                )}
              </button>

              <button
                type="button"
                onClick={handleDownloadZip}
                disabled={!completed || downloading}
                className="inline-flex items-center justify-center gap-2 rounded-xl bg-gradient-to-r from-violet-600 to-indigo-600 px-5 py-2.5 text-sm font-semibold text-white shadow-sm transition hover:from-violet-700 hover:to-indigo-700 disabled:cursor-not-allowed disabled:from-slate-200 disabled:to-slate-200 disabled:text-slate-500"
              >
                {downloading ? (
                  <>
                    <Loader2 className="h-4 w-4 animate-spin" />
                    Downloading ZIP...
                  </>
                ) : (
                  <>
                    <Download className="h-4 w-4" />
                    Download ZIP
                  </>
                )}
              </button>
            </div>

            {!completed && (
              <p className="text-xs text-slate-500">
                Download ZIP unlocks once generation is complete.
              </p>
            )}
          </div>
        </div>
      ) : null}
    </div>
  );
}

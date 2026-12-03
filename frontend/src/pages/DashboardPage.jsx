import { Link } from 'react-router-dom';
import {
  ArrowRight,
  Blocks,
  Boxes,
  FolderGit2,
  Hammer,
  History,
  Sparkles,
} from 'lucide-react';
import { useStoreForge } from '../context/StoreForgeContext';
import { formatModuleLabel } from '../constants/modulesCatalog';
import ApiErrorBanner from '../components/ApiErrorBanner';
import LoadingSpinner from '../components/LoadingSpinner';
import StatusBadge from '../components/StatusBadge';

export default function DashboardPage() {
  const {
    modules,
    modulesLoading,
    modulesError,
    isUsingFallbackCatalog,
    reloadModules,
    selectedModules,
    builds,
  } = useStoreForge();

  const recentBuilds = builds.slice(0, 4);

  return (
    <div className="space-y-8">
      {/* Hero Section */}
      <section className="relative overflow-hidden rounded-2xl border border-slate-200 bg-white p-6 shadow-xs sm:p-8">
        <div className="absolute -right-16 -top-16 h-56 w-56 rounded-full bg-indigo-50 blur-2xl" />
        <div className="relative flex flex-col gap-6 md:flex-row md:items-center md:justify-between">
          <div className="max-w-2xl space-y-3">
            <div className="inline-flex items-center gap-2 rounded-full border border-indigo-100 bg-indigo-50 px-3 py-1 text-xs font-semibold text-indigo-700">
              <Boxes className="h-3.5 w-3.5" />
              StoreForge — Modular Storefront Generator
            </div>
            <h1 className="text-2xl font-bold tracking-tight text-slate-900 sm:text-3xl">
              Welcome to StoreForge
            </h1>
            <p className="text-sm leading-relaxed text-slate-600 sm:text-base">
              Select the e-commerce capabilities you need, validate module dependencies automatically,
              and generate a production-ready Java Spring Boot storefront project packaged as a downloadable ZIP.
            </p>
          </div>

          <div className="flex shrink-0 flex-wrap gap-3">
            <Link
              to="/modules"
              className="inline-flex items-center justify-center gap-2 rounded-xl bg-gradient-to-r from-indigo-600 to-violet-600 px-5 py-3 text-sm font-semibold text-white shadow-sm transition hover:from-indigo-700 hover:to-violet-700"
            >
              <Hammer className="h-4 w-4" />
              Build Project
              <ArrowRight className="h-4 w-4" />
            </Link>
          </div>
        </div>
      </section>

      {modulesError && (
        <ApiErrorBanner
          title="Backend API Unavailable"
          message={modulesError}
          onRetry={reloadModules}
          retrying={modulesLoading}
        />
      )}

      {/* Stats Overview */}
      <section className="grid gap-4 sm:grid-cols-3">
        <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-xs">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-500">
              Total Available Modules
            </span>
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-indigo-50 text-indigo-600">
              <Blocks className="h-4 w-4" />
            </div>
          </div>
          {modulesLoading ? (
            <LoadingSpinner label="Loading modules..." size="sm" />
          ) : (
            <div className="mt-3">
              <p className="text-3xl font-bold text-slate-900">{modules.length}</p>
              <p className="mt-1 text-xs text-slate-500">
                {isUsingFallbackCatalog
                  ? 'Catalog preview (backend offline)'
                  : 'Loaded from Spring Boot API'}
              </p>
            </div>
          )}
        </div>

        <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-xs">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-500">
              Currently Selected
            </span>
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-violet-50 text-violet-600">
              <Sparkles className="h-4 w-4" />
            </div>
          </div>
          <div className="mt-3">
            <p className="text-3xl font-bold text-slate-900">{selectedModules.length}</p>
            <p className="mt-1 text-xs text-slate-500">
              {selectedModules.length > 0 ? (
                <Link to="/configure" className="font-medium text-indigo-600 hover:underline">
                  Continue to Project Config →
                </Link>
              ) : (
                <Link to="/modules" className="font-medium text-indigo-600 hover:underline">
                  Choose storefront modules →
                </Link>
              )}
            </p>
          </div>
        </div>

        <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-xs">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-500">
              Tracked Builds
            </span>
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-blue-50 text-blue-600">
              <FolderGit2 className="h-4 w-4" />
            </div>
          </div>
          <div className="mt-3">
            <p className="text-3xl font-bold text-slate-900">{builds.length}</p>
            <p className="mt-1 text-xs text-slate-500">
              <Link to="/history" className="font-medium text-indigo-600 hover:underline">
                View Build History →
              </Link>
            </p>
          </div>
        </div>
      </section>

      {/* Recently Created Builds */}
      <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-xs">
        <div className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <h2 className="text-lg font-semibold text-slate-900">Recently Created Builds</h2>
            <p className="text-sm text-slate-500">
              Jump back into any recent storefront build to generate or download its ZIP archive.
            </p>
          </div>
          <Link
            to="/history"
            className="inline-flex items-center gap-1.5 text-sm font-semibold text-indigo-600 hover:text-indigo-700"
          >
            <History className="h-4 w-4" />
            View All Builds
          </Link>
        </div>

        {recentBuilds.length === 0 ? (
          <div className="mt-6 rounded-xl border border-dashed border-slate-200 bg-slate-50/70 p-8 text-center">
            <p className="text-sm font-medium text-slate-700">No builds created yet.</p>
            <p className="mt-1 text-xs text-slate-500">
              Select modules and configure your first Spring Boot storefront project.
            </p>
            <Link
              to="/modules"
              className="mt-4 inline-flex items-center gap-1.5 rounded-lg bg-indigo-600 px-4 py-2 text-xs font-semibold text-white transition hover:bg-indigo-700"
            >
              Start Selecting Modules
              <ArrowRight className="h-3.5 w-3.5" />
            </Link>
          </div>
        ) : (
          <div className="mt-5 grid gap-3 sm:grid-cols-2">
            {recentBuilds.map((build) => (
              <Link
                key={build.id}
                to={`/builds/${build.id}`}
                className="flex flex-col justify-between rounded-xl border border-slate-200 p-4 transition hover:border-indigo-300 hover:bg-slate-50/70"
              >
                <div className="flex items-start justify-between gap-2">
                  <div>
                    <h3 className="text-sm font-semibold text-slate-900">
                      {build.projectName}
                    </h3>
                    <p className="mt-0.5 font-mono text-xs text-slate-500">
                      Build #{build.id}
                    </p>
                  </div>
                  <StatusBadge status={build.status} />
                </div>
                <div className="mt-3 flex flex-wrap gap-1.5">
                  {(build.selectedModules || []).map((modId) => (
                    <span
                      key={modId}
                      className="rounded-md bg-slate-100 px-2 py-0.5 text-[11px] font-medium text-slate-700"
                    >
                      {formatModuleLabel(modId)}
                    </span>
                  ))}
                </div>
              </Link>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}

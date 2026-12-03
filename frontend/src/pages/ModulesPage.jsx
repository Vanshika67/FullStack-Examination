import { useNavigate } from 'react-router-dom';
import { ArrowRight, RotateCcw } from 'lucide-react';
import { useStoreForge } from '../context/StoreForgeContext';
import { formatModuleLabel } from '../constants/modulesCatalog';
import ApiErrorBanner from '../components/ApiErrorBanner';
import DependencyAlert from '../components/DependencyAlert';
import LoadingSpinner from '../components/LoadingSpinner';
import ModuleCard from '../components/ModuleCard';

export default function ModulesPage() {
  const navigate = useNavigate();
  const {
    modules,
    modulesLoading,
    modulesError,
    reloadModules,
    selectedModules,
    toggleModule,
    autoSelectDependencies,
    clearSelectedModules,
    dependencyValidation,
  } = useStoreForge();

  const canProceed = selectedModules.length > 0 && dependencyValidation.isValid;

  return (
    <div className="space-y-6">
      {/* Page Header */}
      <div className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-slate-900">
            Select Storefront Modules
          </h1>
          <p className="mt-1 text-sm text-slate-600">
            Choose the e-commerce capabilities to include in your generated Spring Boot project.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2.5">
          {selectedModules.length > 0 && (
            <button
              type="button"
              onClick={clearSelectedModules}
              className="inline-flex items-center gap-1.5 whitespace-nowrap rounded-xl border border-slate-200 bg-white px-3.5 py-2 text-xs font-semibold text-slate-700 shadow-xs transition hover:bg-slate-50"
            >
              <RotateCcw className="h-3.5 w-3.5" />
              Clear Selection
            </button>
          )}
          <button
            type="button"
            disabled={!canProceed}
            onClick={() => navigate('/configure')}
            className={`inline-flex items-center gap-2 whitespace-nowrap rounded-xl px-4 py-2 text-sm font-semibold shadow-xs transition ${
              canProceed
                ? 'bg-indigo-600 text-white hover:bg-indigo-700'
                : 'cursor-not-allowed bg-slate-200 text-slate-500'
            }`}
          >
            Continue to Configure
            <ArrowRight className="h-4 w-4" />
          </button>
        </div>
      </div>

      {modulesError && (
        <ApiErrorBanner
          title="Could not load modules from backend"
          message={modulesError}
          onRetry={reloadModules}
          retrying={modulesLoading}
        />
      )}

      {/* Dependency Validation Banner */}
      <DependencyAlert
        validation={dependencyValidation}
        selectedCount={selectedModules.length}
        onAutoSelect={autoSelectDependencies}
      />

      {/* Module Grid */}
      {modulesLoading ? (
        <div className="rounded-2xl border border-slate-200 bg-white p-10 shadow-xs">
          <LoadingSpinner label="Fetching available modules from StoreForge API..." size="lg" />
        </div>
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {modules.map((mod) => (
            <ModuleCard
              key={mod.id}
              module={mod}
              isSelected={selectedModules.includes(mod.id)}
              selectedIds={selectedModules}
              onToggle={toggleModule}
            />
          ))}
        </div>
      )}

      {/* Bottom Summary Bar */}
      <div className="flex flex-col gap-4 rounded-2xl border border-slate-200 bg-white p-5 shadow-xs sm:flex-row sm:items-center sm:justify-between">
        <div>
          <p className="text-sm font-semibold text-slate-900">
            Selected Modules ({selectedModules.length})
          </p>
          {selectedModules.length === 0 ? (
            <p className="mt-0.5 text-xs text-slate-500">
              Select at least one module above to configure your build.
            </p>
          ) : (
            <div className="mt-2 flex flex-wrap gap-1.5">
              {selectedModules.map((id) => (
                <span
                  key={id}
                  className="rounded-md border border-indigo-200 bg-indigo-50 px-2 py-0.5 text-xs font-medium text-indigo-700"
                >
                  {formatModuleLabel(id)}
                </span>
              ))}
            </div>
          )}
        </div>

        <button
          type="button"
          disabled={!canProceed}
          onClick={() => navigate('/configure')}
          className={`inline-flex shrink-0 items-center justify-center gap-2 whitespace-nowrap rounded-xl px-5 py-2.5 text-sm font-semibold transition ${
            canProceed
              ? 'bg-gradient-to-r from-indigo-600 to-violet-600 text-white shadow-sm hover:from-indigo-700 hover:to-violet-700'
              : 'cursor-not-allowed bg-slate-200 text-slate-500'
          }`}
        >
          Configure Project
          <ArrowRight className="h-4 w-4" />
        </button>
      </div>
    </div>
  );
}

import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ArrowLeft, Blocks, Hammer, Loader2 } from 'lucide-react';
import { useStoreForge } from '../context/StoreForgeContext';
import { formatModuleLabel } from '../constants/modulesCatalog';
import { createBuild, getApiErrorMessage } from '../api/storeforgeApi';
import ApiErrorBanner from '../components/ApiErrorBanner';
import DependencyAlert from '../components/DependencyAlert';

export default function ConfigurePage() {
  const navigate = useNavigate();
  const {
    modules,
    selectedModules,
    autoSelectDependencies,
    dependencyValidation,
    projectName,
    setProjectName,
    recordBuild,
  } = useStoreForge();

  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState(null);
  const [validationError, setValidationError] = useState(null);

  const moduleMap = Object.fromEntries(modules.map((m) => [m.id, m]));
  const selectedModuleDetails = selectedModules.map(
    (id) =>
      moduleMap[id] || {
        id,
        name: formatModuleLabel(id),
        description: 'Selected storefront module.',
      }
  );

  const canCreateBuild =
    projectName.trim().length > 0 &&
    selectedModules.length > 0 &&
    dependencyValidation.isValid &&
    !submitting;

  async function handleCreateBuild(event) {
    event.preventDefault();
    setSubmitError(null);
    setValidationError(null);

    if (!projectName.trim()) {
      setValidationError('Please enter a project name before creating a build.');
      return;
    }

    if (selectedModules.length === 0) {
      setValidationError('Please select at least one module before creating a build.');
      return;
    }

    if (!dependencyValidation.isValid) {
      setValidationError(
        'Cannot create build: resolve missing module dependencies first.'
      );
      return;
    }

    setSubmitting(true);
    try {
      const createdBuild = await createBuild({
        projectName: projectName.trim(),
        selectedModules,
      });

      if (!createdBuild || createdBuild.id === undefined || createdBuild.id === null) {
        throw new Error('Backend did not return a valid Build ID.');
      }

      recordBuild(createdBuild);
      navigate(`/builds/${createdBuild.id}`);
    } catch (error) {
      const message = await getApiErrorMessage(error);
      setSubmitError(message);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="mx-auto max-w-3xl space-y-6">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-slate-900">
            Project Configuration
          </h1>
          <p className="mt-1 text-sm text-slate-600">
            Name your Spring Boot project and review the selected modules before creating the build.
          </p>
        </div>
        <Link
          to="/modules"
          className="inline-flex items-center gap-1.5 text-sm font-semibold text-indigo-600 hover:text-indigo-700"
        >
          <ArrowLeft className="h-4 w-4" />
          Edit Modules
        </Link>
      </div>

      {submitError && (
        <ApiErrorBanner
          title="Failed to Create Build"
          message={submitError}
        />
      )}

      {validationError && (
        <ApiErrorBanner
          title="Invalid Configuration"
          message={validationError}
        />
      )}

      <DependencyAlert
        validation={dependencyValidation}
        selectedCount={selectedModules.length}
        onAutoSelect={autoSelectDependencies}
      />

      <form
        onSubmit={handleCreateBuild}
        className="space-y-6 rounded-2xl border border-slate-200 bg-white p-6 shadow-xs"
      >
        {/* Project Name Input */}
        <div>
          <label
            htmlFor="projectName"
            className="block text-sm font-semibold text-slate-900"
          >
            Project Name
          </label>
          <p className="mt-0.5 text-xs text-slate-500">
            Used as the generated Spring Boot project name and ZIP archive name.
          </p>
          <input
            id="projectName"
            type="text"
            value={projectName}
            onChange={(e) => {
              setProjectName(e.target.value);
              if (validationError) setValidationError(null);
            }}
            placeholder="e.g. MyStore"
            className="mt-2 w-full rounded-xl border border-slate-300 bg-white px-4 py-2.5 text-sm text-slate-900 placeholder:text-slate-400 focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-500/20"
          />
        </div>

        {/* Selected Modules Summary */}
        <div className="border-t border-slate-100 pt-5">
          <div className="flex items-center justify-between">
            <h2 className="text-sm font-semibold text-slate-900">
              Selected Modules Summary ({selectedModules.length})
            </h2>
            <Link
              to="/modules"
              className="text-xs font-semibold text-indigo-600 hover:underline"
            >
              Modify Selection
            </Link>
          </div>

          {selectedModules.length === 0 ? (
            <div className="mt-3 rounded-xl border border-dashed border-slate-200 bg-slate-50 p-6 text-center">
              <Blocks className="mx-auto h-6 w-6 text-slate-400" />
              <p className="mt-2 text-sm font-medium text-slate-700">
                No modules selected yet
              </p>
              <p className="mt-0.5 text-xs text-slate-500">
                Choose modules on the Module Selection page first.
              </p>
              <Link
                to="/modules"
                className="mt-3 inline-flex items-center gap-1.5 rounded-lg bg-indigo-600 px-3.5 py-2 text-xs font-semibold text-white hover:bg-indigo-700"
              >
                Select Modules
              </Link>
            </div>
          ) : (
            <div className="mt-3 space-y-2.5">
              {selectedModuleDetails.map((mod) => (
                <div
                  key={mod.id}
                  className="flex items-center justify-between rounded-xl border border-slate-200 bg-slate-50/70 px-4 py-3"
                >
                  <div>
                    <p className="text-sm font-semibold text-slate-900">
                      {mod.name}
                    </p>
                    <p className="text-xs text-slate-500">{mod.description}</p>
                  </div>
                  <span className="rounded-md bg-indigo-100 px-2.5 py-1 font-mono text-[11px] font-semibold text-indigo-700">
                    {mod.id}
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Submit Payload Preview */}
        {selectedModules.length > 0 && (
          <div className="rounded-xl border border-slate-200 bg-slate-900 p-4 text-slate-100">
            <p className="text-[11px] font-semibold uppercase tracking-wider text-slate-400">
              Build Request Payload
            </p>
            <pre className="mt-2 overflow-x-auto font-mono text-xs leading-relaxed text-indigo-200">
              {JSON.stringify(
                {
                  projectName: projectName.trim() || 'MyStore',
                  selectedModules,
                },
                null,
                2
              )}
            </pre>
          </div>
        )}

        {/* Action Button */}
        <div className="flex flex-col gap-3 border-t border-slate-100 pt-5 sm:flex-row sm:items-center sm:justify-between">
          <p className="text-xs text-slate-500">
            {!dependencyValidation.isValid
              ? 'Resolve missing dependencies before creating a build.'
              : selectedModules.length === 0
                ? 'Select at least one module to continue.'
                : `${selectedModules.map(formatModuleLabel).join(', ')} ready to build.`}
          </p>

          <button
            type="submit"
            disabled={!canCreateBuild}
            className="inline-flex items-center justify-center gap-2 rounded-xl bg-gradient-to-r from-indigo-600 to-violet-600 px-5 py-2.5 text-sm font-semibold text-white shadow-sm transition hover:from-indigo-700 hover:to-violet-700 disabled:cursor-not-allowed disabled:from-slate-300 disabled:to-slate-300 disabled:text-slate-500"
          >
            {submitting ? (
              <>
                <Loader2 className="h-4 w-4 animate-spin" />
                Creating Build...
              </>
            ) : (
              <>
                <Hammer className="h-4 w-4" />
                Create Build
              </>
            )}
          </button>
        </div>
      </form>
    </div>
  );
}

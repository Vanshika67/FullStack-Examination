import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import {
  DEFAULT_MODULES,
  resolveWithDependencies,
  validateModuleDependencies,
} from '../constants/modulesCatalog';
import { fetchModules, getApiErrorMessage, getBuildById } from '../api/storeforgeApi';

const BUILD_HISTORY_STORAGE_KEY = 'storeforge_build_history';

const StoreForgeContext = createContext(null);

function loadStoredBuilds() {
  try {
    const raw = localStorage.getItem(BUILD_HISTORY_STORAGE_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed)
      ? parsed.filter((item) => item && item.id !== undefined && item.id !== null)
      : [];
  } catch {
    return [];
  }
}

export function StoreForgeProvider({ children }) {
  const [modules, setModules] = useState([]);
  const [modulesLoading, setModulesLoading] = useState(true);
  const [modulesError, setModulesError] = useState(null);
  const [isUsingFallbackCatalog, setIsUsingFallbackCatalog] = useState(false);

  const [selectedModules, setSelectedModules] = useState([]);
  const [projectName, setProjectName] = useState('');
  const [builds, setBuilds] = useState(loadStoredBuilds);

  useEffect(() => {
    try {
      localStorage.setItem(BUILD_HISTORY_STORAGE_KEY, JSON.stringify(builds));
    } catch {
      // Ignore storage quota errors
    }
  }, [builds]);

  const reloadModules = useCallback(async () => {
    setModulesLoading(true);
    setModulesError(null);
    try {
      const apiModules = await fetchModules();
      if (apiModules.length > 0) {
        setModules(apiModules);
        setIsUsingFallbackCatalog(false);
      } else {
        setModules(DEFAULT_MODULES);
        setIsUsingFallbackCatalog(true);
        setModulesError('The backend returned an empty module list. Showing standard StoreForge catalog.');
      }
    } catch (error) {
      const message = await getApiErrorMessage(error);
      setModulesError(message);
      setModules(DEFAULT_MODULES);
      setIsUsingFallbackCatalog(true);
    } finally {
      setModulesLoading(false);
    }
  }, []);

  useEffect(() => {
    reloadModules();
  }, [reloadModules]);

  const toggleModule = useCallback((moduleId) => {
    setSelectedModules((prev) =>
      prev.includes(moduleId)
        ? prev.filter((id) => id !== moduleId)
        : [...prev, moduleId]
    );
  }, []);

  const autoSelectDependencies = useCallback(() => {
    setSelectedModules((prev) => resolveWithDependencies(prev, modules));
  }, [modules]);

  const clearSelectedModules = useCallback(() => {
    setSelectedModules([]);
  }, []);

  const dependencyValidation = useMemo(
    () => validateModuleDependencies(selectedModules, modules),
    [selectedModules, modules]
  );

  const recordBuild = useCallback((build) => {
    if (!build || build.id === undefined || build.id === null) return;
    setBuilds((prev) => {
      const existing = prev.find((item) => String(item.id) === String(build.id));
      const merged = {
        ...existing,
        ...build,
        projectName:
          build.projectName ?? existing?.projectName ?? `Build #${build.id}`,
        selectedModules:
          build.selectedModules ?? existing?.selectedModules ?? [],
      };
      const filtered = prev.filter(
        (item) => String(item.id) !== String(build.id)
      );
      return [merged, ...filtered];
    });
  }, []);

  const refreshBuildInHistory = useCallback(
    async (id) => {
      const latest = await getBuildById(id);
      if (latest) {
        recordBuild(latest);
      }
      return latest;
    },
    [recordBuild]
  );

  const value = {
    modules,
    modulesLoading,
    modulesError,
    isUsingFallbackCatalog,
    reloadModules,
    selectedModules,
    toggleModule,
    autoSelectDependencies,
    clearSelectedModules,
    dependencyValidation,
    projectName,
    setProjectName,
    builds,
    recordBuild,
    refreshBuildInHistory,
  };

  return (
    <StoreForgeContext.Provider value={value}>
      {children}
    </StoreForgeContext.Provider>
  );
}

export function useStoreForge() {
  const ctx = useContext(StoreForgeContext);
  if (!ctx) {
    throw new Error('useStoreForge must be used inside a StoreForgeProvider');
  }
  return ctx;
}

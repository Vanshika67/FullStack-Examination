export const DEFAULT_MODULES = [
  {
    id: 'PRODUCTS',
    name: 'Products',
    description: 'Manage product catalogue.',
    dependencies: [],
  },
  {
    id: 'ACCOUNTS',
    name: 'Accounts',
    description: 'User registration and authentication.',
    dependencies: [],
  },
  {
    id: 'CART',
    name: 'Cart',
    description: 'Shopping cart functionality.',
    dependencies: ['PRODUCTS', 'ACCOUNTS'],
  },
  {
    id: 'ORDERS',
    name: 'Orders',
    description: 'Order management.',
    dependencies: ['CART', 'ACCOUNTS'],
  },
  {
    id: 'CHECKOUT',
    name: 'Checkout',
    description: 'Checkout and payment simulation.',
    dependencies: ['CART', 'ACCOUNTS', 'ORDERS'],
  },
  {
    id: 'ADMIN',
    name: 'Admin',
    description: 'Admin dashboard and management.',
    dependencies: ['PRODUCTS', 'ACCOUNTS', 'ORDERS'],
  },
];

const DEFAULT_MODULE_MAP = Object.fromEntries(
  DEFAULT_MODULES.map((mod) => [mod.id, mod])
);

/**
 * Normalizes module payloads from GET /api/modules into a consistent structure.
 */
export function normalizeModulesResponse(rawData) {
  const list = Array.isArray(rawData)
    ? rawData
    : Array.isArray(rawData?.modules)
      ? rawData.modules
      : Array.isArray(rawData?.data)
        ? rawData.data
        : [];

  if (list.length === 0) {
    return [];
  }

  return list.map((item) => {
    if (typeof item === 'string') {
      const id = item.toUpperCase();
      return (
        DEFAULT_MODULE_MAP[id] || {
          id,
          name: formatModuleLabel(id),
          description: 'Storefront feature module.',
          dependencies: [],
        }
      );
    }

    const id = String(item.id ?? item.code ?? item.key ?? item.name ?? '').toUpperCase();
    const fallback = DEFAULT_MODULE_MAP[id];
    const rawDeps = item.dependencies ?? item.requiredModules ?? item.requires ?? fallback?.dependencies ?? [];

    return {
      id,
      name: item.displayName || item.title || fallback?.name || formatModuleLabel(item.name || id),
      description: item.description || fallback?.description || 'Storefront feature module.',
      dependencies: Array.isArray(rawDeps)
        ? rawDeps.map((dep) => String(dep).toUpperCase())
        : [],
    };
  });
}

export function formatModuleLabel(id) {
  const key = String(id || '').toUpperCase();
  if (DEFAULT_MODULE_MAP[key]) {
    return DEFAULT_MODULE_MAP[key].name;
  }
  return key
    .toLowerCase()
    .replace(/_/g, ' ')
    .replace(/\b\w/g, (ch) => ch.toUpperCase());
}

/**
 * Validates selected modules against direct and transitive dependencies.
 * Returns issues per module plus the full list of missing module IDs.
 */
export function validateModuleDependencies(selectedIds, modulesCatalog = DEFAULT_MODULES) {
  const catalogMap = Object.fromEntries(
    modulesCatalog.map((mod) => [mod.id, mod])
  );
  const selectedSet = new Set(selectedIds);
  const issues = [];
  const allMissingSet = new Set();

  // Direct missing dependencies for each selected module
  for (const modId of selectedIds) {
    const mod = catalogMap[modId];
    if (!mod) continue;

    const missingDirect = (mod.dependencies || []).filter((depId) => !selectedSet.has(depId));
    if (missingDirect.length > 0) {
      issues.push({
        moduleId: mod.id,
        moduleName: mod.name,
        requiredIds: mod.dependencies,
        missingIds: missingDirect,
      });
    }
  }

  // Compute full transitive closure so auto-select resolves nested dependencies too
  const queue = [...selectedIds];
  const visited = new Set(selectedIds);
  while (queue.length > 0) {
    const currentId = queue.shift();
    const current = catalogMap[currentId];
    if (!current) continue;

    for (const depId of current.dependencies || []) {
      if (!selectedSet.has(depId)) {
        allMissingSet.add(depId);
      }
      if (!visited.has(depId)) {
        visited.add(depId);
        queue.push(depId);
      }
    }
  }

  const allMissingIds = Array.from(allMissingSet);

  return {
    isValid: issues.length === 0 && allMissingIds.length === 0,
    issues,
    allMissingIds,
  };
}

/**
 * Returns a new array containing selectedIds plus all required direct/transitive dependencies.
 */
export function resolveWithDependencies(selectedIds, modulesCatalog = DEFAULT_MODULES) {
  const { allMissingIds } = validateModuleDependencies(selectedIds, modulesCatalog);
  const combined = new Set([...selectedIds, ...allMissingIds]);
  // Preserve catalog order for clean UI display
  const ordered = modulesCatalog
    .map((m) => m.id)
    .filter((id) => combined.has(id));
  const extra = Array.from(combined).filter((id) => !ordered.includes(id));
  return [...ordered, ...extra];
}

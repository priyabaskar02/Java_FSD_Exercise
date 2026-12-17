/**
 * Normalizes role checks whether backend returns:
 *   user.roles = ['ROLE_ADMIN'] | ['ADMIN']
 *   or user.role = 'ADMIN'
 */
export function getUserRoles(user) {
  if (!user) return [];
  const raw = Array.isArray(user.roles) ? user.roles : user.role ? [user.role] : [];
  return raw.map((r) => String(r).replace(/^ROLE_/, '').toUpperCase());
}

export function isAdmin(user) {
  return getUserRoles(user).includes('ADMIN');
}

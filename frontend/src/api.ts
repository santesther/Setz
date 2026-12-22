export const sair = () => { localStorage.clear(); location.reload(); };

export async function api<T = any>(url: string, body?: unknown, method = body === undefined ? "GET" : "POST"): Promise<T> {
  const token = localStorage.getItem("token");
  const r = await fetch("/api" + url, {
    method,
    headers: { "Content-Type": "application/json", ...(token && { Authorization: `Bearer ${token}` }) },
    body: body === undefined ? undefined : JSON.stringify(body),
  });
  if (r.status === 401 && token) sair();
  const d = await r.json().catch(() => null);
  if (!r.ok) throw new Error(d?.erros?.join(", ") ?? d?.detail ?? "Sem resposta do servidor. O backend está rodando?");
  return d;
}

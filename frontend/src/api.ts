export const sair = () => { localStorage.clear(); location.reload(); };

export async function api<T = any>(url: string, body?: unknown, method = body === undefined ? "GET" : "POST"): Promise<T> {
  const token = localStorage.getItem("token");
  const semConexao = () => { throw new Error("Não conseguimos conectar. Verifique sua internet e tente de novo."); };
  const r = await fetch("/api" + url, {
    method,
    headers: { "Content-Type": "application/json", ...(token && { Authorization: `Bearer ${token}` }) },
    body: body === undefined ? undefined : JSON.stringify(body),
  }).catch(semConexao);
  if (r.status === 401 && token) sair();
  const d = await r.json().catch(() => null);
  if (!r.ok) throw new Error(
    r.status === 400 ? "Confira as informações preenchidas e tente de novo."
    : r.status >= 500 ? "Algo deu errado do nosso lado. Tente de novo em alguns instantes."
    : d?.detail ?? "Não foi possível concluir. Tente de novo.");
  return d;
}

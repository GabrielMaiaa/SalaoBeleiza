// Funções comuns às telas do salão

// Chama a API e devolve o JSON; em erro lança a mensagem enviada pelo GlobalExceptionHandler ({"erro": "..."})
async function chamar(url, opcoes = {}) {
  const resp = await fetch(url, { headers: { 'Content-Type': 'application/json' }, ...opcoes });
  if (!resp.ok) {
    let msg = 'Não foi possível concluir a operação.';
    try { const corpo = await resp.json(); msg = corpo.erro || corpo.mensagem || msg; } catch (_) {}
    throw new Error(msg);
  }
  return resp.status === 204 ? null : resp.json();
}

const moeda = v => Number(v ?? 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
const esc = t => String(t ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

// Aceita "2027-01-10T14:00:00" ou array [2027,1,10,14,0]
function dataBR(valor) {
  if (!valor) return '';
  const d = Array.isArray(valor) ? new Date(valor[0], valor[1] - 1, valor[2], valor[3] || 0, valor[4] || 0) : new Date(valor);
  return d.toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });
}

const NOMES_STATUS = { PENDENTE: 'Pendente', CONFIRMADO: 'Confirmado', CONCLUIDO: 'Concluído', CANCELADO: 'Cancelado' };

// Sessão simples guardada no navegador
function usuarioLogado() {
  try { return JSON.parse(sessionStorage.getItem('usuario')); } catch (_) { return null; }
}
function exigirPerfil(perfil) {
  const u = usuarioLogado();
  if (!u || u.perfil !== perfil) { location.href = 'login.html'; return null; }
  return u;
}
function sair() {
  sessionStorage.clear();
  location.href = 'login.html';
}

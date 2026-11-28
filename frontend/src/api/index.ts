import { api, refreshAccessToken, tokens } from './client';
import type { AuthResponse, ChatMessage, Conversation, DocumentItem, Persona, PersonaId, User } from '../types';

export const authApi = {
  login: (email: string, password: string) =>
    api.post<AuthResponse>('/auth/login', { email, password }).then((r) => r.data),
  register: (email: string, password: string, displayName: string) =>
    api.post<AuthResponse>('/auth/register', { email, password, displayName }).then((r) => r.data),
  me: () => api.get<User>('/auth/me').then((r) => r.data),
};

export interface ConversationInput {
  title?: string;
  persona?: PersonaId;
  customInstructions?: string;
  useDocuments?: boolean;
}

export const conversationApi = {
  personas: () => api.get<Persona[]>('/personas').then((r) => r.data),
  list: () => api.get<Conversation[]>('/conversations').then((r) => r.data),
  create: (input: ConversationInput) => api.post<Conversation>('/conversations', input).then((r) => r.data),
  update: (id: number, input: ConversationInput) =>
    api.patch<Conversation>(`/conversations/${id}`, input).then((r) => r.data),
  remove: (id: number) => api.delete(`/conversations/${id}`),
  async exportMarkdown(id: number) {
    const r = await api.get<Blob>(`/conversations/${id}/export`, { responseType: 'blob' });
    const disposition = String(r.headers['content-disposition'] ?? '');
    const name = /filename="?([^";]+)"?/.exec(disposition)?.[1] ?? `conversation-${id}.md`;
    const url = URL.createObjectURL(r.data);
    const a = Object.assign(document.createElement('a'), { href: url, download: name });
    a.click();
    URL.revokeObjectURL(url);
  },
};

export const documentApi = {
  list: () => api.get<DocumentItem[]>('/documents').then((r) => r.data),
  upload: (file: File) => {
    const form = new FormData();
    form.append('file', file);
    return api.post<DocumentItem>('/documents', form).then((r) => r.data);
  },
  remove: (id: number) => api.delete(`/documents/${id}`),
};

export interface StreamHandlers {
  onDelta: (text: string) => void;
  onDone: (info: { messageId: number; title: string }) => void;
  onError: (message: string) => void;
}

export const chatApi = {
  history: (conversationId: number) =>
    api.get<ChatMessage[]>(`/chat/${conversationId}/messages`).then((r) => r.data),

  /**
   * POSTs the message and reads the Server-Sent Events stream with fetch, so the JWT travels in the
   * Authorization header instead of the URL. Returns a function that cancels the stream.
   */
  stream(conversationId: number, content: string, handlers: StreamHandlers): () => void {
    const controller = new AbortController();

    const open = (token: string | null) =>
      fetch(`/api/chat/${conversationId}/stream`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Accept: 'text/event-stream',
          ...(token ? { Authorization: `Bearer ${token}` } : {}),
        },
        body: JSON.stringify({ content }),
        signal: controller.signal,
      });

    (async () => {
      try {
        let res = await open(tokens.access);
        if (res.status === 401) {
          const fresh = await refreshAccessToken();
          if (!fresh) { window.dispatchEvent(new Event('nova:logout')); return; }
          res = await open(fresh);
        }
        if (!res.ok || !res.body) {
          const body = await res.json().catch(() => null);
          handlers.onError(body?.message ?? `Request failed (${res.status})`);
          return;
        }

        const reader = res.body.getReader();
        const decoder = new TextDecoder();
        let buffer = '';
        for (;;) {
          const { value, done } = await reader.read();
          if (done) break;
          buffer += decoder.decode(value, { stream: true });
          let sep: number;
          while ((sep = buffer.search(/\r?\n\r?\n/)) !== -1) {
            const raw = buffer.slice(0, sep);
            buffer = buffer.slice(sep).replace(/^\r?\n\r?\n/, '');
            dispatch(raw, handlers);
          }
        }
      } catch (e) {
        if ((e as Error).name !== 'AbortError') handlers.onError('Connection lost. Please try again.');
      }
    })();

    return () => controller.abort();
  },
};

function dispatch(raw: string, handlers: StreamHandlers) {
  let event = 'message';
  const data: string[] = [];
  for (const line of raw.split(/\r?\n/)) {
    if (line.startsWith('event:')) event = line.slice(6).trim();
    else if (line.startsWith('data:')) data.push(line.slice(5).replace(/^ /, ''));
  }
  if (!data.length) return;
  const payload = JSON.parse(data.join('\n'));
  if (event === 'delta') handlers.onDelta(payload.delta);
  else if (event === 'done') handlers.onDone(payload);
  else if (event === 'error') handlers.onError(payload.delta);
}

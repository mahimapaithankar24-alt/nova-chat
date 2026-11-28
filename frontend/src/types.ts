export interface User {
  id: number;
  email: string;
  displayName: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  user: User;
}

export type PersonaId = 'ASSISTANT' | 'CODER' | 'TUTOR' | 'CONCISE';

export interface Persona {
  id: PersonaId;
  label: string;
  description: string;
}

export interface Conversation {
  id: number;
  title: string;
  persona: PersonaId;
  customInstructions: string | null;
  useDocuments: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface ChatMessage {
  id: number;
  role: 'USER' | 'ASSISTANT';
  content: string;
  model: string | null;
  createdAt: string;
}

export interface DocumentItem {
  id: number;
  fileName: string;
  contentType: string | null;
  fileSize: number | null;
  chunkCount: number | null;
  status: 'PROCESSING' | 'READY' | 'FAILED';
  errorMessage: string | null;
  createdAt: string;
}

export interface Entry {
  id: number;
  title: string;
  content: string;
  moodName: string | null;
  moodEmoji: string | null;
  userId: number;
  createdAt: string;
  tagIds: number[] | null;
}

export interface EntryCreate {
  title: string;
  content: string;
  moodName: string | null;
  tagIds?: number[];
}
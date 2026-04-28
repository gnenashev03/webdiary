export interface MoodHistory {
  id: number;
  userId: number;
  moodName: string | null;
  moodEmoji: string | null;
  trackedAt: string;
  note: string | null;
}

export interface MoodHistoryCreate {
  userId: number;
  moodId: number;
  note?: string;
}
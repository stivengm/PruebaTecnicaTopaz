export type NoticeKind = 'success' | 'error' | 'info';

export interface NoticeMessage {
  kind: NoticeKind;
  text: string;
}

export function Notice({ notice, onClose }: { notice: NoticeMessage | null; onClose?: () => void }) {
  if (!notice) return null;
  return (
    <div className={`notice notice-${notice.kind}`} role={notice.kind === 'error' ? 'alert' : 'status'}>
      <span>{notice.text}</span>
      {onClose && (
        <button type="button" className="notice-close" onClick={onClose}>
          ×
        </button>
      )}
    </div>
  );
}

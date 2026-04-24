import * as Dialog from '@radix-ui/react-dialog'

interface ConfirmDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  title: string
  description: string
  confirmLabel?: string
  cancelLabel?: string
  onConfirm: () => void
  destructive?: boolean
}

export function ConfirmDialog({
  open,
  onOpenChange,
  title,
  description,
  confirmLabel = 'Confirmar',
  cancelLabel = 'Cancelar',
  onConfirm,
  destructive = false,
}: ConfirmDialogProps) {
  return (
    <Dialog.Root open={open} onOpenChange={onOpenChange}>
      <Dialog.Portal>
        <Dialog.Overlay className="fixed inset-0 bg-black/60 backdrop-blur-sm z-50" />
        <Dialog.Content className="fixed left-1/2 top-1/2 z-50 w-full max-w-md -translate-x-1/2 -translate-y-1/2 rounded-xl border border-border bg-bg-elevated p-6 shadow-xl">
          <Dialog.Title className="text-lg font-semibold text-text">{title}</Dialog.Title>
          <Dialog.Description className="mt-2 text-sm text-text-muted">{description}</Dialog.Description>
          <div className="mt-6 flex justify-end gap-3">
            <button
              onClick={() => onOpenChange(false)}
              className="rounded-lg border border-border px-4 py-2 text-sm text-text-muted transition-all duration-200 hover:border-text-faint hover:text-text"
            >
              {cancelLabel}
            </button>
            <button
              onClick={() => { onConfirm(); onOpenChange(false) }}
              className={
                destructive
                  ? 'rounded-lg border border-red-500 px-4 py-2 text-sm text-red-400 transition-all duration-200 hover:bg-red-500/10'
                  : 'rounded-lg bg-accent px-4 py-2 text-sm font-bold text-black transition-all duration-200 hover:bg-accent-hover'
              }
            >
              {confirmLabel}
            </button>
          </div>
        </Dialog.Content>
      </Dialog.Portal>
    </Dialog.Root>
  )
}

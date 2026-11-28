// Backend'in ApiResponse hatasını forma uygun hale getirir
export function parseApiError(error) {
  if (!error.response) {
    return { message: 'Sunucuya ulaşılamadı', fieldErrors: {} }
  }
  const body = error.response.data ?? {}
  return {
    message: body.message ?? 'Beklenmeyen bir hata oluştu',
    fieldErrors: body.errors ?? {},
  }
}

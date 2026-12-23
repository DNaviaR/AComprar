import { isAxiosError } from 'axios'
import type { ApiProblem } from './types'

/** Extrae el Problem Details de un error de axios, o devuelve uno genérico. */
export function toApiProblem(error: unknown): ApiProblem {
  if (isAxiosError<ApiProblem>(error) && error.response?.data?.detail) {
    return error.response.data
  }
  return {
    status: 0,
    title: 'Error inesperado',
    detail: 'No se ha podido completar la operación. Inténtalo de nuevo.',
  }
}

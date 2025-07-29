
import { z } from 'zod';

export const createVehicleSchema = z.object({
  marca: z.string().min(2, 'A marca deve ter no mínimo 2 caracteres.'),
  modelo: z.string().min(1, 'O modelo é obrigatório.'),
  ano: z.number().min(1886, 'O ano de fabricação parece inválido.'),
  quilometragem: z.number().nonnegative('A quilometragem não pode ser negativa.'),
  preco: z.number().positive('O preço deve ser um valor positivo.'),
  cor: z.string().optional(),
  descricao: z.string().max(500, 'A descrição não pode exceder 500 caracteres.').optional(),
  renavam: z.number().nonnegative('O RENAVAM não pode ser negativo.').optional(),
  documentacao: z.string().max(2048, 'A documentação não pode exceder 2048 caracteres.').optional(),
    tipo: z.enum(['carro', 'moto', 'caminhonete', 'caminhao'], {
        message: 'Tipo de veículo inválido.'
    }),
    status: z.enum(['disponivel', 'vendido', 'reservado'], {
        message: 'Status de veículo inválido.'
    }),
    imagem: z.string({ message: 'A URL da imagem deve ser válida.' }).optional(),
    proprietarioId: z.uuid({ message: 'O ID do proprietário deve ser um UUID válido.' }),
    tenantId: z.uuid({ message: 'O ID do inquilino deve ser um UUID válido.' }),
    createdAt: z.date().optional(),
    updatedAt: z.date().optional(),
    deletedAt: z.date().optional(),
});

export const updateVehicleSchema = createVehicleSchema.partial();
export type CreateVehicleInput = z.infer<typeof createVehicleSchema>;
export type UpdateVehicleInput = z.infer<typeof updateVehicleSchema>;
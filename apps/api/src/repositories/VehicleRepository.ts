import { CreateVehicleInput, UpdateVehicleInput } from '../schemas/vehicle.schema';
import crypto from 'crypto'; 
export type Vehicle = {
  id: string;
  marca: string;
  modelo: string;
  ano: number;
  quilometragem: number;
  preco: number;
  cor?: string;
  descricao?: string;
  createdAt: Date;
  updatedAt: Date;
};

export class VehicleRepository {
  
  private vehicles: Vehicle[] = [];

  async create(data: CreateVehicleInput): Promise<Vehicle> {
    const newVehicle: Vehicle = {
      id: crypto.randomUUID(),
      ...data,
      createdAt: new Date(),
      updatedAt: new Date(),
    };

    // Sua lógica para adicionar o newVehicle ao array 'vehicles' aqui...

    return newVehicle;
  }

  async findMany(): Promise<Vehicle[]> {
    // Sua lógica para retornar todos os veículos do array aqui...
    
    return []; // Altere esta linha
  }

  async findById(id: string): Promise<Vehicle | null> {
    // Sua lógica para encontrar um veículo pelo ID no array aqui...
    // Dica: use o método .find() dos arrays.

    return null; // Altere esta linha
  }

  async update(id: string, data: UpdateVehicleInput): Promise<Vehicle | null> {
    // Sua lógica para encontrar e atualizar um veículo no array aqui...
    // Dica: encontre o índice do veículo e substitua-o.

    return null; // Altere esta linha
  }

  async delete(id: string): Promise<void> {
    // Sua lógica para remover um veículo do array aqui...
    // Dica: use o método .filter() ou .splice().
  }
}
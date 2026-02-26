package com.vehicledealer.inventory.features.vehicle;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class VehicleExportService {

    private final VehicleRepository vehicleRepository;

    @Transactional(readOnly = true)
    public void exportToCsv(PrintWriter writer) {
        writer.println("ID,Marca,Modelo,Versao,Ano,Preco");

        try (Stream<Vehicle> vehicleStream = vehicleRepository.streamAllBy()) {
            vehicleStream.forEach(v -> writer.println(
                    v.getId() + "," +
                    v.getMake() + "," +
                    v.getModel() + "," +
                    v.getVersion() + "," +
                    v.getModelYear() + "," +
                    v.getPrice()
            ));
        }
    }
}

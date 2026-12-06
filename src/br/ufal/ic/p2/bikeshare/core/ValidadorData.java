package br.ufal.ic.p2.bikeshare.core;

import br.ufal.ic.p2.bikeshare.exceptions.DataInvalidaException;
import br.ufal.ic.p2.bikeshare.exceptions.DataNaoPodeSerNulaException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class ValidadorData {

    public static LocalDateTime validarEConverter(String dataStr)
            throws DataNaoPodeSerNulaException, DataInvalidaException {
        String texto = ValidadorTexto.exigirNaoNulo(dataStr, DataNaoPodeSerNulaException::new);
        String[] partes = texto.split(" ");
        if (partes.length != 2) {
            throw new DataInvalidaException();
        }
        LocalDate data = converterData(partes[0]);
        LocalTime hora = converterHora(partes[1]);
        return LocalDateTime.of(data, hora);
    }

    public static LocalDate validarEConverterDataApenas(String dataStr)
            throws DataNaoPodeSerNulaException, DataInvalidaException {
        String texto = ValidadorTexto.exigirNaoNulo(dataStr, DataNaoPodeSerNulaException::new);
        if (texto.contains(" ") || texto.contains(":")) {
            throw new DataInvalidaException();
        }
        return converterData(texto);
    }

    private static LocalDate converterData(String dataParte) throws DataInvalidaException {
        String[] partesData = dataParte.split("/");
        if (partesData.length != 3) {
            throw new DataInvalidaException();
        }
        try {
            int dia = Integer.parseInt(partesData[0]);
            int mes = Integer.parseInt(partesData[1]);
            int ano = Integer.parseInt(partesData[2]);
            if (ano < 1000 || ano > 9999) {
                throw new DataInvalidaException();
            }
            return LocalDate.of(ano, mes, dia);
        } catch (DateTimeException | NumberFormatException e) {
            throw new DataInvalidaException();
        }
    }

    private static LocalTime converterHora(String horaParte) throws DataInvalidaException {
        String[] partesHora = horaParte.split(":");
        if (partesHora.length != 2) {
            throw new DataInvalidaException();
        }
        try {
            int hora = Integer.parseInt(partesHora[0]);
            int minuto = Integer.parseInt(partesHora[1]);
            return LocalTime.of(hora, minuto);
        } catch (DateTimeException | NumberFormatException e) {
            throw new DataInvalidaException();
        }
    }
}

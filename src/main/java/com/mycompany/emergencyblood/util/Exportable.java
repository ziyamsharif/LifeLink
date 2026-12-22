package com.mycompany.emergencyblood.util;

import java.io.IOException;

public interface Exportable {
    void exportToFile(String filePath) throws IOException;
}

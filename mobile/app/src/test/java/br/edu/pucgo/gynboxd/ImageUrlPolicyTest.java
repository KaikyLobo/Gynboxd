package br.edu.pucgo.gynboxd;

import org.junit.Test;
import static org.junit.Assert.*;

public class ImageUrlPolicyTest {
    @Test public void aceitaUrlHttpsEOEnderecoLocalDeDesenvolvimento() {
        assertEquals("https://example.com/capa.png?versao=2", ImageUrlPolicy.normalize(" https://example.com/capa.png?versao=2 "));
        assertEquals("http://10.0.2.2:8080/capa", ImageUrlPolicy.normalize("http://10.0.2.2:8080/capa"));
    }
    @Test public void nullVazioEUrlInvalidaUsamFallbackSemAbrirArquivoLocal() {
        for (String url : new String[]{null, "", "  ", "foo", "file:///sdcard/imagem", "content://fotos/1", "javascript:alert(1)", "https://", "https://bad host/image", "https://user:pass@example.com/a"}) {
            assertNull(url, ImageUrlPolicy.normalize(url));
        }
    }
    @Test public void releaseNaoAceitaHttpNemLocalEDebugNaoAceitaHttpExterno() {
        assertNull(ImageUrlPolicy.normalize("http://localhost:8080/a", false));
        assertNull(ImageUrlPolicy.normalize("http://127.0.0.1/a", false));
        assertNull(ImageUrlPolicy.normalize("http://example.com/a", true));
        assertNull(ImageUrlPolicy.normalize("https://example.com:99999/a", false));
        assertNotNull(ImageUrlPolicy.normalize("http://10.0.2.2:8080/a", true));
        assertNotNull(ImageUrlPolicy.normalize("https://example.com/a", false));
    }
}

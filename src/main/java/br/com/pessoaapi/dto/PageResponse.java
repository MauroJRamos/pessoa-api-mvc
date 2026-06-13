package br.com.pessoaapi.dto;

import lombok.*;
import org.springframework.data.domain.Page;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {

    private List<T> conteudo;
    private int paginaAtual;
    private int totalPaginas;
    private long totalElementos;
    private int tamanhoPagina;
    private boolean primeira;
    private boolean ultima;

    public static <T> PageResponse<T> de(Page<T> page) {
        return PageResponse.<T>builder()
                .conteudo(page.getContent())
                .paginaAtual(page.getNumber())
                .totalPaginas(page.getTotalPages())
                .totalElementos(page.getTotalElements())
                .tamanhoPagina(page.getSize())
                .primeira(page.isFirst())
                .ultima(page.isLast())
                .build();
    }
}
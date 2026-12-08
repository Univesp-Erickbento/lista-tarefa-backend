package com.familia.listadetarefas;

import com.familia.listadetarefas.application.service.FamilyService;
import com.familia.listadetarefas.domain.exception.BadRequestException;
import com.familia.listadetarefas.domain.exception.ResourceNotFoundException;
import com.familia.listadetarefas.domain.model.Family;
import com.familia.listadetarefas.domain.model.User;
import com.familia.listadetarefas.domain.port.out.FamilyRepository;
import com.familia.listadetarefas.domain.port.out.UserRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FamilyServiceTest {

    @Test
    void vinculaRamoExistenteSemDuplicarMembrosOuFamilia() {
        FamilyRepository repository = mock(FamilyRepository.class);
        UUID parentId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        Family parent = family(parentId, null, "PRINCIPAL", "FAM-PARENT");
        Family branch = family(branchId, null, "PRINCIPAL", "FAM-8634C1A9");

        when(repository.findById(parentId)).thenReturn(Optional.of(parent));
        when(repository.findByCodigoConviteIgnoreCase("FAM-8634C1A9")).thenReturn(Optional.of(branch));
        when(repository.save(branch)).thenReturn(branch);
        when(repository.findByParentFamilyId(parentId)).thenReturn(List.of(), List.of(branch));

        User admin = adminIn(parent);
        List<Family> result = new FamilyService(repository)
                .vincularRamoExistente(parentId, "  FAM-8634C1A9  ", admin);

        assertEquals(parentId, branch.getParentFamilyId());
        assertEquals(2, result.size());
        verify(repository, times(1)).save(branch);
    }

    @Test
    void retornaNotFoundQuandoCodigoNaoExiste() {
        FamilyRepository repository = mock(FamilyRepository.class);
        UUID parentId = UUID.randomUUID();
        Family parent = family(parentId, null, "PRINCIPAL", "FAM-PARENT");
        when(repository.findById(parentId)).thenReturn(Optional.of(parent));
        when(repository.findByCodigoConviteIgnoreCase("FAM-INEXISTENTE")).thenReturn(Optional.empty());
        when(repository.findAll()).thenReturn(List.of());

        assertThrows(ResourceNotFoundException.class,
                () -> new FamilyService(repository).vincularRamoExistente(
                        parentId, "FAM-INEXISTENTE", adminIn(parent)));
    }

    @Test
    void impedeAutoVinculo() {
        FamilyRepository repository = mock(FamilyRepository.class);
        UUID parentId = UUID.randomUUID();
        Family parent = family(parentId, null, "PRINCIPAL", "FAM-PARENT");
        when(repository.findById(parentId)).thenReturn(Optional.of(parent));
        when(repository.findByCodigoConviteIgnoreCase("FAM-PARENT")).thenReturn(Optional.of(parent));

        assertThrows(BadRequestException.class,
                () -> new FamilyService(repository).vincularRamoExistente(
                        parentId, "FAM-PARENT", adminIn(parent)));
    }

    @Test
    void impedeCicloAoTentarVincularAscendente() {
        FamilyRepository repository = mock(FamilyRepository.class);
        UUID parentId = UUID.randomUUID();
        UUID targetId = UUID.randomUUID();
        Family parent = family(parentId, targetId, "RAMO", "FAM-PARENT");
        Family target = family(targetId, null, "PRINCIPAL", "FAM-TARGET");

        when(repository.findById(parentId)).thenReturn(Optional.of(parent));
        when(repository.findById(targetId)).thenReturn(Optional.of(target));
        when(repository.findByCodigoConviteIgnoreCase("FAM-TARGET")).thenReturn(Optional.of(target));

        assertThrows(BadRequestException.class,
                () -> new FamilyService(repository).vincularRamoExistente(
                        parentId, "FAM-TARGET", adminIn(parent)));
    }

    @Test
    void buscaFamiliaPeloCodigoParaPrevia() {
        FamilyRepository repository = mock(FamilyRepository.class);
        Family branch = family(UUID.randomUUID(), null, "PRINCIPAL", "FAM-SILVA");
        branch.setEndereco("Rua das Flores, 10");
        when(repository.findByCodigoConviteIgnoreCase("fam-silva")).thenReturn(Optional.of(branch));

        Family encontrada = new FamilyService(repository)
                .buscarPorCodigo("  fam-silva  ", adminIn(family(UUID.randomUUID(), null, "PRINCIPAL", "FAM-OTHER")));

        assertEquals("FAM-SILVA", encontrada.getCodigoConvite());
        assertEquals("Rua das Flores, 10", encontrada.getEndereco());
    }

    @Test
    void vinculaRamoMantendoNomeERotuloSeparado() {
        FamilyRepository repository = mock(FamilyRepository.class);
        UUID parentId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        Family parent = family(parentId, null, "PRINCIPAL", "FAM-PARENT");
        Family branch = family(branchId, null, "PRINCIPAL", "FAM-SILVA");
        branch.setNome("Família Silva");

        when(repository.findById(parentId)).thenReturn(Optional.of(parent));
        when(repository.findByCodigoConviteIgnoreCase("FAM-SILVA")).thenReturn(Optional.of(branch));
        when(repository.save(branch)).thenReturn(branch);
        when(repository.findByParentFamilyId(parentId)).thenReturn(List.of());

        new FamilyService(repository).vincularRamoExistente(
                parentId, "FAM-SILVA", "Vizinho", adminIn(parent));

        assertEquals("Família Silva", branch.getNome());
        assertEquals("Vizinho", branch.getRotuloRamo());
        assertEquals(parentId, branch.getParentFamilyId());
    }

    @Test
    void listaEBuscaFamiliaDaEstruturaAutorizada() {
        FamilyRepository repository = mock(FamilyRepository.class);
        UUID parentId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        Family parent = family(parentId, null, "PRINCIPAL", "FAM-PARENT");
        Family branch = family(branchId, parentId, "RAMO", "RAMO-1");
        when(repository.findById(parentId)).thenReturn(Optional.of(parent));
        when(repository.findByParentFamilyId(parentId)).thenReturn(List.of(branch));

        FamilyService service = new FamilyService(repository);
        List<Family> estrutura = service.listarTodas(adminIn(parent));
        when(repository.findById(branchId)).thenReturn(Optional.of(branch));

        assertEquals(2, estrutura.size());
        assertEquals(branchId, service.buscar(branchId, adminIn(parent)).getId());
    }

    @Test
    void editaNomeEEnderecoDoRamo() {
        FamilyRepository repository = mock(FamilyRepository.class);
        UUID parentId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        Family parent = family(parentId, null, "PRINCIPAL", "FAM-PARENT");
        Family branch = family(branchId, parentId, "RAMO", "RAMO-1");
        when(repository.findById(branchId)).thenReturn(Optional.of(branch));
        when(repository.findById(parentId)).thenReturn(Optional.of(parent));
        when(repository.save(branch)).thenReturn(branch);

        Family editada = new FamilyService(repository)
                .editar(branchId, "Família da Mamãe", "Rua Nova, 10", adminIn(parent));

        assertEquals("Família da Mamãe", editada.getNome());
        assertEquals("Rua Nova, 10", editada.getEndereco());
        verify(repository).save(branch);
    }

    @Test
    void excluiRamoSemMembrosOuDescendentes() {
        FamilyRepository repository = mock(FamilyRepository.class);
        UserRepository users = mock(UserRepository.class);
        UUID parentId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        Family parent = family(parentId, null, "PRINCIPAL", "FAM-PARENT");
        Family branch = family(branchId, parentId, "RAMO", "RAMO-1");
        when(repository.findById(branchId)).thenReturn(Optional.of(branch));
        when(repository.findById(parentId)).thenReturn(Optional.of(parent));
        when(repository.findByParentFamilyId(branchId)).thenReturn(List.of());
        when(users.findByFamilyId(branchId)).thenReturn(List.of());

        new FamilyService(repository, users).excluir(branchId, adminIn(parent));

        verify(repository).deleteById(branchId);
    }

    @Test
    void rejeitaExclusaoDeRamoComMembros() {
        FamilyRepository repository = mock(FamilyRepository.class);
        UserRepository users = mock(UserRepository.class);
        UUID parentId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        Family parent = family(parentId, null, "PRINCIPAL", "FAM-PARENT");
        Family branch = family(branchId, parentId, "RAMO", "RAMO-1");
        when(repository.findById(branchId)).thenReturn(Optional.of(branch));
        when(repository.findById(parentId)).thenReturn(Optional.of(parent));
        when(repository.findByParentFamilyId(branchId)).thenReturn(List.of());
        when(users.findByFamilyId(branchId)).thenReturn(List.of(adminIn(branch)));

        assertThrows(BadRequestException.class,
                () -> new FamilyService(repository, users).excluir(branchId, adminIn(parent)));
        verify(repository, never()).deleteById(branchId);
    }

    @Test
    void rejeitaRamoQueJaPossuiVinculo() {
        FamilyRepository repository = mock(FamilyRepository.class);
        UUID parentId = UUID.randomUUID();
        UUID otherParentId = UUID.randomUUID();
        Family parent = family(parentId, null, "PRINCIPAL", "FAM-PARENT");
        Family branch = family(UUID.randomUUID(), otherParentId, "RAMO", "FAM-BRANCH");

        when(repository.findById(parentId)).thenReturn(Optional.of(parent));
        when(repository.findByCodigoConviteIgnoreCase("FAM-BRANCH")).thenReturn(Optional.of(branch));

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> new FamilyService(repository).vincularRamoExistente(
                        parentId, "FAM-BRANCH", adminIn(parent)));
        assertTrue(exception.getMessage().contains("já está vinculado"));
        verify(repository, never()).save(any(Family.class));
    }

    private static Family family(UUID id, UUID parentId, String type, String code) {
        Family family = new Family();
        family.setId(id);
        family.setNome("Família " + code);
        family.setTipo(type);
        family.setCodigoConvite(code);
        family.setParentFamilyId(parentId);
        return family;
    }

    private static User adminIn(Family family) {
        User user = new User();
        user.setFamily(family);
        user.setPodeGerenciarTarefas(true);
        return user;
    }
}

package Ecom.Ecommerce.service.item;

import Ecom.Ecommerce.exceptions.NotFoundException;
import Ecom.Ecommerce.model.item.Item;
import Ecom.Ecommerce.repository.item.ItemRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ItemServiceImplTest {

    @Mock
    private ItemRepo itemRepo;

    @InjectMocks
    private ItemServiceImpl itemService;

    @Test
    void getItemById_returnsItem_whenItExists() {
        Item laptop = new Item(1, "Laptop", "laptop.png", 3500.99, 5);
        when(itemRepo.getItemById(1)).thenReturn(laptop);

        Item result = itemService.getItemById(1);

        assertThat(result).isEqualTo(laptop);
    }

    @Test
    void getItemById_throwsNotFound_whenItemIsMissing() {
        when(itemRepo.getItemById(99)).thenReturn(null);

        assertThatThrownBy(() -> itemService.getItemById(99))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void searchItemsByName_returnsAllItems_whenNameIsBlank() {
        List<Item> all = List.of(new Item(1, "Laptop", "laptop.png", 3500.0, 5));
        when(itemRepo.getAllItems()).thenReturn(all);

        List<Item> result = itemService.searchItemsByName("   ");

        assertThat(result).hasSize(1);
        verify(itemRepo, never()).searchItemsByName("   ");
    }

    @Test
    void searchItemsByName_trimsTheSearchText() {
        when(itemRepo.searchItemsByName("phone")).thenReturn(List.of());

        itemService.searchItemsByName(" phone ");
        verify(itemRepo).searchItemsByName("phone");
    }
}

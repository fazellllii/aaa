package ma.provinceberkane.cp_myProject._pageable;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Value;

import java.util.List;



@Value
public class PageSupport<T> {

    public static final String FIRST_PAGE_NUM = "0";
    public static final String DEFAULT_PAGE_SIZE = "100";

    List<T> content;
    int number;
    int size;
    long totalElements;




    @JsonProperty
    public long totalPages() {
        return size > 0 ? (totalElements - 1) / size + 1 : 0;
    }

    @JsonProperty
    public boolean first() {
        return number == Integer.parseInt(FIRST_PAGE_NUM);
    }

    @JsonProperty
    public boolean last() {
        return (number + 1) * size >= totalElements;
    }

    public void setContent(List<T> dtoList) {
    }

    public void setTotalElements(long totalElements) {
    }

    public void setTotalPages(long l) {
    }

    public void setSize(int size) {
    }

    public void setNumber(int number) {
    }




}

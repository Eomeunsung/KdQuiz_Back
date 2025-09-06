package kdquiz.game.dto;

import lombok.Data;
import lombok.extern.log4j.Log4j2;
import lombok.Builder;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Log4j2
@Data
public class PageResponseDto<E> {

    private List<E> dtoList;

    private List<Integer> pageNumberList;

    private PageRequestDto pageRequestDto;

    private boolean prev, next;

    private long totalCount;

    private int prevPage, nextPage;

    private int totalPage, current;

    @Builder(builderMethodName = "withAll")
    public PageResponseDto(List<E> dtoList, PageRequestDto pageRequestDto, long total){
        this.dtoList = dtoList;
        this.pageRequestDto = pageRequestDto;
        this.totalCount = total;

        //끝 end
        int end = (int) (Math.ceil(pageRequestDto.getPage() / 10.0)) * 10;

        int start = end - 9;

        //총 마지막 페이지
        int last = (int)(Math.ceil(totalCount/(double)pageRequestDto.getSize()));

        if(end > last){
            end = last;
        }
        this.prev = start > 1; //boolean
        this.next = totalCount > end * pageRequestDto.getSize();

       this.pageNumberList =  IntStream.rangeClosed(start, end).boxed().collect(Collectors.toList());
       log.info("Page넘버 리스트 "+this.pageNumberList);

       this.prevPage = prev ? start-1 : 0;

       this.nextPage = next ? end+1 : 0;
    }
}

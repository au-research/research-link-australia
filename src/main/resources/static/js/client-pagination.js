/**
 * Generates an array of numbers from `start` up to `stop` where it increments by `step`.
 *
 * ? Adapted from: https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Array/from#sequence_generator_range
 * 
 * @param {number} start - The starting value of the sequence.
 * @param {number} stop - The end value of the sequence.
 * @param {number} [step=1] - The amount to increment by. May be negative for descending ranges.
 * 
 * @returns {number[]} An array containing the generated numeric sequence.
 * 
 * @example
 * range(0, 5);        
 * [0, 1, 2, 3, 4]
 * 
 */
function range (start, stop, step = 1) {
    return Array.from(
        { length: Math.ceil((stop - start) / step) },
        (_, i) => start + i * step,
    );
}

/**
 * Creates a nested array from a given array by grouping splitting the items into group of `data_per_page` each.
 *
 * @param {Object[]} data - The array of items to paginate.
 * @param {number} [items_per_page=10] - The number of items on each page.
 * 
 * @returns {Object[][]} A new array where each element is an array of up to `data_per_page` items from the original data.
 *
 * @example
 * paginateData([1,2,3,4,5,6,7,8,9,10,11]);
 * [
 *   [1,2,3,4,5,6,7,8,9,10],
 *   [11]
 * ]
 * 
 */
function paginateData(data, items_per_page = 10) {
    return data.reduce((acc, cur, idx) => {
        if (idx % items_per_page === 0) {
            acc.push([]);
        }
        if (acc.length > 0) {
            acc[acc.length - 1].push(cur);
        }
        return acc;
    }, []);
}

/**
 * Capitalises a word by uppercasing its first character and lowercasing the rest.
 *
 * @param {string} word - The input word to transform.
 * 
 * @returns {string} The capitalised word.
 *
 */
function capitalise(word) {
    return word.charAt(0).toUpperCase() + word.slice(1).toLowerCase()
}


/**
 * For a given string, add spaces between camel-cased strings and lowercase it.
 * 
 * @param {string} target 
 * 
 * @returns {string}
 */
function split_camel_casing(target) {
    const result = target.replace(/([a-z])([A-Z])/g, '$1 $2');
    return result.toLowerCase();
}

/**
 * Create the placeholder text based on the object's keys that we are searching by.
 * 
 * @param {string[]} searchableKeys - Keys which correlate to the original object's keys.
 * 
 * @returns {string}
 */
function buildPlaceholder(searchableKeys) {
    if (searchableKeys.length===0) {
        return '';
    }
    const formatted_keys = searchableKeys.flatMap((key)=>split_camel_casing(Array.isArray(key) ? key[0] : key ));
    const formatted_text = formatted_keys.length > 1
        ? formatted_keys.slice(0, -1).join(', ') + ' or ' + formatted_keys[formatted_keys.length - 1]
        : formatted_keys[0];
    return `Search by ${formatted_text}`;
}

/**
 * Retrieves the value from a nested object or array based on a list of keys.
 * 
 * @param {Object} obj - The object to traverse.
 * @param {string|(string|number)[]} keys - Keys that represent the path to the desired value.
 * 
 * @returns {any} - The value found at the specified key path. If the path is invalid, returns `undefined`. The returned value can be any type: object, array, string, number, or undefined.
 */
function getNestedValue(obj, keys) {
    let current = obj;
    if (!Array.isArray(keys)) {
        return obj[keys];
    }

    for (let key of keys) {
        if (current === null || current === undefined) {
            return undefined;
        }
        if (Array.isArray(current)) {
            key = Number(key);
            current = current[key];
        } else if (typeof current === 'object') {
            current = current[key];
        } else {
            return undefined;
        }
    }

    return current;
}

/**
 * Updates the given section by the chosen page size, and/or by the searched string, and scrolls to the top of the section.
 * 
 * @param {Object} pageSections - All of the page sections and their data.
 * @param {string} key - The key which correlates to the section's data defined within pageSections. 
 * @param {string} id - The 'id' HTML attribute to scroll to.
 * @param {string} searched_term - The section's search input value.
 * @param {number} current_page_size - The section's page size value.
 * @param {Object[]} data - The original (unpaginated) data which is being searched by the searched_term.
 * @param {string[]} searchableKeys - Defines which keys from the data object to use for the search.
 * 
 * @returns {void}
 */
function updatePageSectionBySizeAndSearch(pageSections, key, id, searched_term, current_page_size, data, searchableKeys) {
    if (searched_term==="") {
        updateItemsPerPageSection(pageSections, key, current_page_size);
        $(`#${id}`)[0].scrollIntoView();
        return;
    }
    const lower_searched_term = searched_term.toLowerCase();
    const found = data.filter((item)=>searchableKeys.some((key)=>{
        const value = getNestedValue(item, key);
        if (value===undefined||value===null) {
            return false;
        }
        return value.toLowerCase().includes(lower_searched_term);
    }));
    updateItemsPerPageSection(pageSections, key, current_page_size, found);
    $(`#${id}`)[0].scrollIntoView();
}

/**
 * Initialises all page sections by paginating their data and triggering a render for each section's content and page navigation.
 *
 * ? For how the Thymeleaf data gets processed into JS, refer to the docs here: https://www.thymeleaf.org/doc/tutorials/3.1/usingthymeleaf.html#javascript-inlining
 * 
 * @param {Object} pageSections - An object whose keys represent section names and whose values contain metadata and data required to render each section.
 * <script th:inline="javascript"> // ! Thymeleaf JavaScript Inlining
 *     const sections = {
 *         researcher: {
 *             data: [[${ grant.getResearchers() }]], // ! Thymeleaf Data
 *             contentId: 'researcher-content',       // ! ID where content will be rendered
 *             paginationId: 'researcher-pagination', // ! ID where pagination will be rendered
 *             cardRenderer: createResearcherCard,    // ! Template defined in: src/main/resources/static/js/template-literals.js
 *             pageNumber: 0
 *         },
 *         relatedOrganisation: {
 *             data: [[${ grant.getOrganisations() }]],          // ! Thymeleaf Data
 *             contentId: 'related-organisation-content',        // ! ID where content will be rendered
 *             paginationId: 'related-organisation-pagination',  // ! ID where pagination will be rendered
 *             cardRenderer: createRelatedOrganisationCard,      // ! Template defined in: src/main/resources/static/js/template-literals.js
 *             pageNumber: 0
 *         }
 *     };
 * </script>
 *
 * @returns {void}
 * 
 */
function initialisePageSections(pageSections) {
    Object.entries(pageSections).forEach(([key, section]) => {
        const { data, headerId, id, searchableKeys, term } = section;
        const inputId = `${term.replace(" ", "")}-search`;
        const pageSizeId = `${term.replace(" ", "")}-page-size`;
        if (pageSections[key].data!==null && pageSections[key].data.length>0) {
            updateItemsPerPageSection(pageSections, key);
            renderSectionHeader(headerId, pageSizeId, inputId, data, term, searchableKeys);
            
            $("#" + pageSizeId).on("change", function() {
                const current_search = $("#" + inputId).val().trim();
                const new_page_size = +$(this).val();
                updatePageSectionBySizeAndSearch(pageSections, key, id, current_search, new_page_size, data, searchableKeys);
            });

            // TODO -> Debounce this!
            $("#" + inputId).on("keyup", function() {
                let searched_term = $(this).val().trim();
                const page_size = $("#" + pageSizeId);
                let current_page_size = 10;
                if (page_size===undefined) {
                    current_page_size = +$("#" + pageSizeId).val();
                }
                updatePageSectionBySizeAndSearch(pageSections, key, id, searched_term, current_page_size, data, searchableKeys);
            });
        }
    });
}

/**
 * Renders a specific page section by updating its current page number, rendering its content, and rending its pagination controls.
 *
 * @param {Object} pageSections -An object whose keys represent section names and whose values contain metadata and data required to render each section.
 * @param {string} sectionKey - The key identifying which section to render.
 * @param {number} item_per_page - The maximum amount of items being shown on a page at a given time.
 * @param {undefined|Object[]} [search_results=undefined] - The data referred to instead when the user has filtered the results via searchbar.
 * 
 * @returns {void}
 */
function updateItemsPerPageSection(pageSections, sectionKey, items_per_page=10, search_results=undefined) {
    if (pageSections[sectionKey]!==undefined) {
        const current_page = 0;
        pageSections[sectionKey] = {
            ...pageSections[sectionKey],
            paginatedData: paginateData(
                search_results===undefined ? pageSections[sectionKey].data : search_results, 
                items_per_page
            ),
            pageNumber: current_page
        };
        renderSection(pageSections, sectionKey, current_page, items_per_page, search_results===undefined ? undefined : search_results.length);
    }
}

/**
 * Renders a specific page section by updating its current page number, rendering its content, and rending its pagination controls.
 *
 * @param {Object} pageSections - An object whose keys represent section names and whose values contain metadata and data required to render each section.
 * @param {string} sectionKey  The key identifying which section to render.
 * @param {number} [pageNumber=0] - The page index to render for the specified section.
 * @param {number} [items_per_page=10] - The maximum amount of items being shown on a page at a given time.
 * @param {undefined|number} [filtered_total=undefined] - The total when the data has been filtered using the search bar.
 *
 * @returns {void}
 * 
 */
function renderSection(pageSections, sectionKey, pageNumber=0, items_per_page=10, filtered_total=undefined) {
    const section = pageSections[sectionKey];
    section.pageNumber = pageNumber;
    renderSectionContent(section.contentId, section.paginatedData, section.pageNumber, section.cardRenderer, filtered_total);
    renderSectionPagination(
        section.paginationId, 
        section.paginatedData, 
        section.pageNumber, 
        (page)=>{
            $(`#${section.id}`)[0].scrollIntoView();
            renderSection(pageSections, sectionKey, page, items_per_page, filtered_total);
        },
        filtered_total===undefined ? section.data.length : filtered_total, 
        items_per_page,
        section.term
    );
}

/**
 * Renders the content of a single paginated section by generating and inserting cards for all items on the current page.
 *
 * @param {string} content_id - The ID of the element where the section's content should be rendered.
 * @param {Object[][]} section_paginated_items - A nested array where each sub-array represents one page of items.
 * @param {number} current_section_page - The index of the currently selected page.
 * @param {(item: Object) => HTMLElement} createCard - A function responsible for generating a card for each item.
 * @param {undefined|number} [filtered_total=undefined] - The total when the data has been filtered using the search bar.
 *
 * @returns {void}
 * 
 */
function renderSectionContent(content_id, section_paginated_items, current_section_page, createCard, filtered_total) {
    const $section = $("#" + content_id);
    $section.empty();

    if (filtered_total===0) {
        $section.append($("<p>").addClass("no-result").text("Your search didn't return any results."));
        return;
    }

    const current_paginated_items = section_paginated_items[current_section_page];
    if (current_paginated_items!==undefined) {
        section_paginated_items[current_section_page].forEach(item => {
            $section.append(createCard(item));
        });
    }
}

/**
 * Add the search bar input and conditionally, the page size select box, to the section header.
 * 
 * @param {string} header_id - The id of the header to append search bar and select box to.
 * @param {string} page_size_id - The auto-generated id to assign to select box element.
 * @param {string} input_id - The auto-generated id to assign to the input element.
 * @param {Object[]} section_data - The original (unpaginated) data.
 * @param {string} term - The name of the item within this section which is being paginated.
 * @param {string|(string|number)[]} searchableKeys - The keys from the data object to use for the search.
 * 
 * @returns {void}
 */
function renderSectionHeader(header_id, page_size_id, input_id, section_data, term, searchableKeys) {
    const $section_header = $("#" + header_id);

    const $section_search = $("<div>").addClass("related-section-search");
    $section_search.append($("<i>").addClass("fa fa-search"));
    $section_search.append($("<input>").attr("id", input_id).attr("placeholder", buildPlaceholder(searchableKeys)).attr("type", "text"));

    if (section_data.length<10) {
        $section_header.append($section_search)
        return;
    }

    const $page_size = $("<div>").addClass("records-per-page");
    $page_size.append($("<label>").attr("for", page_size_id).text(`${term} per page:`));
    const $select = $("<select>").attr("id", page_size_id).addClass("form-select form-select-sm");
    $select.append([10, 25, 50, 100].map((page_size)=>{
        const $option = $("<option>").attr("value", `${page_size}`).text(page_size);
        // if (section_data.length<=page_size) {
        //     $option.attr("disabled", true);
        // }
        return $option[0]
    }));
    $page_size.append($select)
    $section_header.append($page_size)
    $section_header.append($section_search)
}

/**
 * Renders pagination controls based on the current page.
 *
 * @param {string} pagination_id - The ID of the element where pagination controls should be rendered.
 * @param {Object[][]} section_paginated_items -  A nested array where each sub-array represents one page of items.
 * @param {number} current_section_page - The index of the currently selected page.
 * @param {(page: number) => void} updatePage - Function triggered when a user clicks on a page's button.
 * @param {number} total_items - The total number of items (may vary when being filtered using the search bar).
 * @param {number} item_per_page - The maximum amount of items being shown on a page at a given time.
 * @param {string} term - The name of the item within this section which is being paginated.
 *
 * @returns {void}
 *
 */
function renderSectionPagination(pagination_id, section_paginated_items, current_section_page, updatePage, total_items, items_per_page, term) {
    const $navigation = $("#" + pagination_id);
    $navigation.empty();
    
    if (section_paginated_items[current_section_page]===undefined) {
        return;
    }

    const total_pages = section_paginated_items.length;
    if (total_pages>1) {
        const gap = 2;
        let first_page_number = Math.max(current_section_page - gap, 0);
        let last_page_number  = Math.min((current_section_page + gap) + 1, total_pages);
    
        if (((current_section_page - first_page_number) < gap) && (total_pages > (gap * gap))) {
            last_page_number = (gap * gap) + 1;
        }
        if (((last_page_number - current_section_page) <= gap) && (total_pages > (gap * gap))) {
            first_page_number = (total_pages - gap * gap) - 1;
        }
    
        const isFirstPage = current_section_page === 0;
        const isLastPage  = current_section_page + 1 === total_pages;
    
        const directionalButton = (disabled, icon, label, target_page) => {
            const $listItem = $("<li>").addClass("page-item").addClass(disabled ? "disabled" : "");
            const $button = $("<button>")
                .addClass("page-link")
                .attr('attributeName', label)
                .html(`<span><i class="fa ${icon}"></i></span>`);
    
            if (!disabled) {
                $button.on('click', ()=>updatePage(target_page));
            }
            $listItem.append($button);
            return $listItem[0];
        }
    
        const pageButtons = range(first_page_number, last_page_number).map(index => {
            const active = index === current_section_page;
            const listItem = $("<li>").addClass("page-item").addClass(active ? "active" : "");
            const button = $("<button>").addClass("page-link").text(index + 1);
    
            if (!active) {
                button.on('click', ()=>updatePage(index));
            }
    
            listItem.append(button);
            return listItem[0];
        });
    
        const $pagination = $("<ul>").addClass("pagination justify-content-center");
        $pagination.append([
            directionalButton(isFirstPage, "fa-angle-double-left", "Go-to First Page", 0),
            directionalButton(isFirstPage, "fa-angle-left", "Go-to Previous Page", current_section_page - 1),
            ...pageButtons,
            directionalButton(isLastPage, "fa-angle-right", "Go-to Next Page", current_section_page + 1),
            directionalButton(isLastPage, "fa-angle-double-right", "Go-to Last Page", total_pages - 1),
        ]);
    
        $navigation.append($pagination);
    }
    const inner_text = section_paginated_items[current_section_page].length===1 
        ? "1"
        : `${(current_section_page*items_per_page)+1}-${(current_section_page*items_per_page)+section_paginated_items[current_section_page].length}`;
    const $listItem = $("<p>").text(`Showing ${inner_text} of ${total_items} ${term}`);
    $navigation.append($listItem)
}
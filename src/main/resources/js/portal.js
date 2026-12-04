// Portal Javascript
// Requires jQuery!
function changePlaceholderText(selectedOption) {
    selectedOption = selectedOption.trim(); // Remove any whitespace
    switch (selectedOption) {
        case "Researcher":
            $("#search").attr('placeholder', "Search by researcher's name or research expertise");
            break;
        case "Organisation":
            $("#search").attr('placeholder', "Search by organisation name or its focus area");
            break;
        case "Funded Activity":
            $("#search").attr('placeholder', "Search by title, funding provider, or keywords");
            break;
        default:
            $("#search").attr('placeholder', "Search for research and linkages");
    }
}

function showTargetSearchFields() {
    let target = $('#target').val();
    let targetElement = $('#search-advanced-selector_' + target);
    $("div[id*='search-advanced-selector_']:not(.d-none)").addClass("d-none");
    targetElement.removeClass("d-none");
}


function capitaliseWords(inputString) {
    // Split the string into words
    var words = inputString.toLowerCase().split(' ');

    // Capitalize the first letter of each word
    for (var i = 0; i < words.length; i++) {
        words[i] = words[i].charAt(0).toUpperCase() + words[i].substring(1);
    }

    // Join the words back together
    return words.join(' ');
}

// Document Ready
$(function() {

    // Add slideDown animation to Bootstrap nav dropdown when expanding.
    $('#nav-portal .dropdown').on('show.bs.dropdown', function () {
      $(this).find('.dropdown-menu').first().stop(true, true).slideDown('fast');
    });

    // Add slideUp animation to Bootstrap nav dropdown when collapsing.
    $('#nav-portal .dropdown').on('hide.bs.dropdown', function () {
      $(this).find('.dropdown-menu').first().stop(true, true).slideUp('fast');
    });

    // Enable Bootstrap 5 tooltips
    $('[data-bs-toggle="tooltip"]').each(function(index) {
        return new bootstrap.Tooltip($(this));
    });

    // Enable Bootstrap 5 popovers
    $('[data-bs-toggle="popover"]').each(function(index) {
        return new bootstrap.Popover($(this));
    });

    // Show back to top button if scrolled past 100px
	$(window).on('scroll',function () {
        if($(this).scrollTop() > 100) {
            $('#back-to-top').fadeIn();
        } else {
            $('#back-to-top').fadeOut();
        }
    });

    // Scroll body to 0px on click
    $('#back-to-top').on('click', function() {
        $('body,html').animate({
            scrollTop: 0
        }, 400);
        return false;
    });

    $(".quick-search").on('click', function() {
        $("#search").text( $(this).text() );
    });

    // JavaScript code to handle icon click event
    $('#advancedSearchButton').on('click', function() {
        showTargetSearchFields();
        $('#advancedSearchModal').modal('show');
    });

    // JavaScript code to handle form submission
    $('#searchButton').on('click', function() {
        //Retrieve form data and perform Elasticsearch search
        var target = document.getElementById('target').value;
        console.log('Clicked on Search button' + target);
        var divNode = document.getElementById('search-advanced-selector_'+target);
        var inputNodes = divNode.querySelectorAll('input, select');
        var aq='';
        // inputNode.name is research-topic, title, identifier , inputNode.value is what we type
        var first= true;
        inputNodes.forEach(function(inputNode) {
            if (inputNode.type === 'text' && inputNode.value !== '') {
                if(first){
                    aq = aq + inputNode.name + ':' + inputNode.value;
                    first= false;
                }
                else {
                    aq = aq + ','+ inputNode.name + ':' + inputNode.value;
                }
            }
            else if (inputNode.tagName.toLowerCase() === 'select') {
                var selectedOption = inputNode.options[inputNode.selectedIndex].value;
                //console.log('Clicked on Selected Option -->' + selectedOption);
                if (first) {
                    aq = aq + inputNode.name + ':' + selectedOption;
                    first = false;
                } else {
                    aq = aq + ',' + inputNode.name + ':' + selectedOption;
                }
            }
        });
        console.log("&aq="+aq);
        document.getElementById('advance-search').value=aq;
        document.getElementById('submitBtn').click();
    });

    $('#banner-search-nav .nav-link').on('click', function (e) {
        e.preventDefault(); // Stops the link adding # to url
        var value = $(this).attr('data-value');
        var title = $(this).attr('data-title');
        // $('#selected-option').text(title);
        $('#banner-search-nav .nav-link.active').removeClass("active");
        $(this).addClass("active");
        changePlaceholderText(title);
        $('#target').val(value);
        showTargetSearchFields();
    });

    $('.search-dropdown').on('click', function(e) {
        e.preventDefault(); // Stops the link adding # to url
        var value = $(this).attr('data-value');
        var title = $(this).attr('data-title');
        $('#selected-option').text(title);
        changePlaceholderText(title);
        $('#target').val(value);
        showTargetSearchFields();
    });
});


export function toTitleCase(label) {
    if (!label) return '';

    const lowerWords = new Set(['and', 'or', 'the', 'of', 'in', 'on', 'at', 'to', 'a', 'an', 'for']);
    const knownAcronyms = new Map([
        ['nhmrc', 'NHMRC'],
        ['arc', 'ARC'],
        ['csiro', 'CSIRO']
    ]);

    function isAcronym(token) {
        const core = token.replace(/[^A-Za-z]/g, '');
        return core.length >= 2 && core === core.toUpperCase();
    }

    function isMixedCase(seg) {
        // preserve any natural camelCase/mixedCase segment
        return /[A-Z].*[a-z]|[a-z].*[A-Z]/.test(seg);
    }

    const words = label.split(/\s+/);

    return words.map((rawWord, index, arr) => {
        const prev = index > 0 ? arr[index - 1] : '';
        const prevEndsWithOpenBracket = /[\(\[\{“"']$/.test(prev);

        // split into leading punctuation + rest
        const match = rawWord.match(/^([^A-Za-zÀ-ÖØ-öø-ÿ]*)(.*)$/);
        const leading = match[1];
        const rest = match[2];

        let segIndex = 0;

        const processed = rest.replace(/\p{L}+/gu, (segment) => {
            const lowerSeg = segment.toLowerCase();

            // 1) Known acronyms (CSIRO, ARC…)
            if (knownAcronyms.has(lowerSeg)) {
                return knownAcronyms.get(lowerSeg);
            }

            // 2) Detect natural mixedCase (AgResearch, eResearch, BioTech…)
            if (isMixedCase(segment)) {
                return segment; // leave exactly as-is
            }

            // 3) Uppercase acronyms (already all caps)
            if (isAcronym(segment)) {
                return segment.toUpperCase();
            }

            // 4) Normal title-case rules
            const isFirstWord = index === 0 && segIndex === 0;
            const isSmallWord = lowerWords.has(lowerSeg);

            const shouldCapitalize =
                isFirstWord ||
                prevEndsWithOpenBracket ||
                !isSmallWord;

            segIndex++;

            if (!shouldCapitalize) {
                return segment.toLowerCase();
            }

            return segment.charAt(0).toUpperCase() + segment.slice(1).toLowerCase();
        });
        return leading + processed;
    }).join(' ');
}
window.toTitleCase = toTitleCase;

document.addEventListener("DOMContentLoaded", function() {

    // Get the dropdown menu element
    var dropdownMenu = document.querySelector('.dropdown-menu.dashboard-selector');
    if(dropdownMenu!=null){

        // Get all dropdown items within the dropdown menu
        var dropdownItems = dropdownMenu.querySelectorAll('.dropdown-item-db');


        // Get the dropdown button element
        var dropdownButton = document.getElementById("dbdropdownMenuButton");

        // Get the iframe element
        var iframe = document.getElementById("dashboard-iframe");

        // Function to set iframe src and clear filters
        function setIframeSrcAndClearFilters(selectedId) {
            // Check if selectedId is valid
            if (selectedId) {
                // Clear filters by modifying the URL
                var clearedUrl = clearFilters(selectedId);
                iframe.src = clearedUrl;
            } else {
                console.error("Invalid selectedId:", selectedId);
            }
        }

        function clearFilters(url) {
            // Check if URL already contains query parameters
            if (url.indexOf('?') !== -1) {
                // Append '&' if query parameters already exist
                return url + '&_g=(filters:!())';
            } else {
                // Append '?' if no query parameters exist
                return url + '?_g=(filters:!())';
            }
        }

        // Set initial iframe src and clear filters
        setIframeSrcAndClearFilters(dropdownItems[0].getAttribute('data-value'));


        // Add the 'selected' attribute to the first dropdown item
        dropdownItems[0].setAttribute('selected', 'selected');

        // Set the dropdown button text to the text of the selected option
        dropdownButton.textContent = dropdownItems[0].textContent;
        // Add event listener to each dropdown item
        dropdownItems.forEach(function (item) {
            item.addEventListener("click", function () {
                // Get selected option value
                var selectedId = this.getAttribute('data-value');
                // Set iframe src and clear filters
                setIframeSrcAndClearFilters(selectedId);
                document.querySelector('#dbdropdownMenuButton').textContent = this.getAttribute('data-title');
            });
        });
    }


    function createBarChart() {
        if (typeof vocabData != 'undefined') {
            // Filter out null or undefined labels
            var filteredData = vocabData.filter(d => d.label != null);

            // Take top 5
            var topData = filteredData.length > 5 ? filteredData.slice(0, 5) : filteredData;

            // Apply title casing to display labels
            topData.forEach(d => {
                d.displayLabel = toTitleCase(d.label);
            });

            // Set up chart dimensions
            var margin = { top: 20, right: 20, bottom: 30, left: 40 };
            var containerWidth = document.getElementById('bar-chart-container').offsetWidth;
            var containerHeight = 300;
            var width = containerWidth - margin.left - margin.right;
            var height = containerHeight - margin.top - margin.bottom;

            // Remove any existing SVG
            d3.select("#bar-chart-container svg").remove();

            // Define scales
            var xScale = d3.scaleLinear()
                .domain([0, d3.max(topData, d => d.count)])
                .range([0, width]);

            // Use a unique key for the y-scale domain to prevent overwriting
            var yScale = d3.scaleBand()
                .domain(topData.map(d => `${d.type || ''}-${d.version || ''}-${d.label}`))
                .range([0, height])
                .padding(0.1);

            // Create the SVG container
            var svg = d3.select("#bar-chart-container")
                .append("svg")
                .attr("width", width + margin.left + margin.right)
                .attr("height", height + margin.top + margin.bottom)
                .append("g")
                .attr("transform", `translate(${margin.left},${margin.top})`);

            // Color scale for fading purple color
            var colorScale = d3.scaleLinear()
                .domain([d3.max(topData, d => d.count), 0])
                .range(["#8E489B", "#f8b20e"]);

            // Draw bars
            svg.selectAll(".bar")
                .data(topData)
                .enter().append("rect")
                .attr("class", "bar")
                .attr("width", d => xScale(d.count))
                .attr("height", yScale.bandwidth())
                .attr("y", d => yScale(`${d.type || ''}-${d.version || ''}-${d.label}`))
                .attr("fill", d => colorScale(d.count));

            // Add text labels inside bars (title-cased labels)
            svg.selectAll(".label")
                .data(topData)
                .enter().append("text")
                .attr("class", "label")
                .attr("x", 5)
                .attr("y", d => yScale(`${d.type || ''}-${d.version || ''}-${d.label}`) + yScale.bandwidth() / 2)
                .attr("dy", "0.35em")
                .attr("text-anchor", "start")
                .attr("fill", "white")
                .text(d => d.displayLabel);

            // Add count labels on the right end of each bar
            svg.selectAll(".count-label")
                .data(topData)
                .enter().append("text")
                .attr("class", "count-label")
                .attr("x", d => xScale(d.count) - 5)
                .attr("y", d => yScale(`${d.type || ''}-${d.version || ''}-${d.label}`) + yScale.bandwidth() / 2)
                .attr("dy", "0.35em")
                .attr("text-anchor", "end")
                .attr("fill", "white")
                .text(d => `(${d.count})`);
        }
    }

    const pageSizeSelects = document.querySelectorAll('.page-size-select');
    pageSizeSelects.forEach(function(pageSizeSelect) {
        pageSizeSelect.addEventListener('change', function() {
            const currentUrl = new URL(window.location.href);
            const params = currentUrl.searchParams;
            
            params.set('size', this.value);
            params.set('page', '0');
            
            window.location.href = currentUrl.toString();
        });
    });
    
    // Call the createBarChart function initially
    createBarChart();

    // Function to handle resizing of the window
    function rescale() {
        // Call the createBarChart function to redraw the chart
        createBarChart();
    }

    // Listen for window resize events
    window.addEventListener("resize", rescale);

    // Select all FOR subject labels inside the researcher summary
    document.querySelectorAll('[th\\:each] a span, .tclabel').forEach(span => {
        const text = span.textContent.trim();
        span.textContent = toTitleCase(text);
    });

});


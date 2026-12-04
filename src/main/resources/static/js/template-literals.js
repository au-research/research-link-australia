function createResearcherCard(researcher) {
    const $div = $("<div>")
        .addClass("card bg-light mb-2");

    $div.html(`
        <div class="card-body">
            <div class="card-labels">
                <span></span>
                <span class="badge-label">Researcher</span>
            </div>
            <h3 class="card-title">${researcher?.["fullName"]}</h3>
            <p>
                <img src="/images/orcid_icon.png" alt="Orcid icon."/>
                <a class="z-3 position-relative" href="https://orcid.org/${researcher?.["orcid"]}" target="_blank">
                    <span>${researcher?.["orcid"]}</span>
                    <i class="fa fa-external-link-alt"></i>
                </a>
            </p>
            <a class="card-link" href="/view/researcher?id=${researcher?.["id"]}">
                <span class="card-link-btn">View Researcher</span>
            </a>
        </div>
    `);

    return $div[0];
}

function createFundingCard(grant) {
    const $div = $("<div>")
        .addClass("card bg-light mb-2");

    $div.html(`
        <div class="card-body">
            <div class="card-labels">
            <span></span>
            <span class="badge-label">Grant</span>
            </div>

            <h3>${grant.title ? grant.title.split(' ').map(word => capitalise(word)).join(' ') : ''}</h3>

            <p>
                <strong>Start Date: </strong>
                ${
                    grant.startDate 
                    ? (new Date(grant.startDate).getDate() === 1 && new Date(grant.startDate).getMonth() === 0) 
                    ? `${new Date(grant.startDate).getFullYear()}` 
                        : new Date(grant.startDate).toLocaleDateString("en-AU", { month: '2-digit', year: 'numeric' }) 
                        : 'Start date not available'
                }
            </p>

            <p>
                <strong>End Date: </strong>
                ${
                    grant.endDate 
                    ? (new Date(grant.endDate).getDate() === 1 && new Date(grant.endDate).getMonth() === 0) 
                    ? `${new Date(grant.endDate).getFullYear()}` 
                        : new Date(grant.endDate).toLocaleDateString("en-AU", { month: '2-digit', year: 'numeric' }) 
                        : 'End date not available'
                }
            </p>

            ${
                grant.fundingAmount != null 
                ? `<p><strong>Amount: </strong><span>${new Intl.NumberFormat("en-AU", { style: "currency", currency: 'AUD' }).format(grant.fundingAmount)}</span></p>` 
                : ''
            }

            ${
                grant.grantSummary
                ? `<p>
                    <strong>Summary: </strong>
                    <span class="clamped-text">${grant.grantSummary}</span>
                    <button aria-label="Toggle to show more details" aria-expanded="false" class="more-details read-more-btn" />
                </p>`
                : ""
            }

            <p><strong>Funder: </strong><span>${toTitleCase(grant.funder)}</span></p>
     
            <a href="/view/grant?id=${grant.id}" class="card-link">
                <span class="card-link-btn">View Funded Activity</span>
            </a>
        </div>
    `);

    return $div[0];
}

function createRelatedOrganisationCard(organisation) {
    const $div = $("<div>")
        .addClass("card bg-light mb-2");

    $div.html(`
        <div class="card-body">
            <div class="card-labels">
                <span></span>
                <span class="badge-label">Organisation</span>
            </div>

            <h3 class="card-title">
                ${toTitleCase(organisation.name)}
            </h3>

            <p>
                <strong>Location: </strong>
                ${
                    organisation.countries && organisation.countries.length > 0 
                    ? organisation.countries[0] 
                    : 'No location found'
                }
            </p>

            <a href="/view/organisation?id=${organisation.id}" class="card-link">
                <span class="card-link-btn">View Organisation</span>
            </a>
        </div>
    `);
    
    return $div[0];
}

function createPatentCard(patent) {
    const $div = $("<div>")
        .addClass("card bg-light mb-2");

    $div.html(`
        <div class="card-body">
            <h5 class="card-title">
                ${
                    patent.inventionTitles && patent.inventionTitles.length > 0
                    ? capitalise(patent.inventionTitles[0].text)
                    : patent.jurisdiction + ' ' + patent.docNumber + ' ' + patent.kind
                }
            </h5>

            <div class="row">
                <div class="col-md-6">
                    <p class="label-class"><strong>Document ID: </strong>
                    ${patent.docNumber}
                    </p>
                </div>
                <div class="col-md-6"></div>
            </div>

            <div class="row">
                <div class="col-md-6">
                    <p class="label-class"><strong>Lens ID: </strong>
                        <a href="https://www.lens.org/lens/patent/${patent.lensId}/frontpage" target="_blank" class="text-class">
                            ${patent.lensId}
                        </a>
                    </p>
                </div>
                <div class="col-md-6">
                    <p class="label-class"><strong>Published Date: </strong>
                        ${new Date(patent.datePublished).toLocaleDateString("en-AU")}
                    </p>
                </div>
            </div>

            <div class="row">
                <div class="col-md-6">
                    <p class="label-class"><strong>Jurisdiction: </strong>
                        ${patent.jurisdiction}
                    </p>
                </div>
                <div class="col-md-6">
                    ${
                        patent?.publicationType!==undefined 
                        ? `<p class="label-class"><strong>Publication Type: </strong>
                            ${patent?.publicationType.toLowerCase().split('_').map(word => capitalise(word)).join(' ')}
                        </p>`
                        : ''
                    }
                </div>
            </div>

            <div class="row">
                <div class="col-md-6">
                    <p class="label-class">
                        <strong>Kind </strong>
                        <i class="fa fa-info-circle icon" data-bs-toggle="tooltip"
                            title="Kind refers to the patent document kind code, which varies by jurisdiction. For more information about different kind codes, see: Patent Kind Codes."
                            data-bs-original-title="Kind refers to the patent document kind code, which varies by jurisdiction. For more information about different kind codes, see: <a href='https://support.lens.org/knowledge-base/patent-kind-codes/'>Patent Kind Codes</a>"
                            data-bs-html="true"></i>
                        <strong>: </strong>
                        ${patent.kind}
                    </p>
                </div>
                <div class="col-md-6">
                    <p class="label-class">
                        <strong>Legal Status </strong>
                        <i class="fa fa-info-circle icon" data-bs-toggle="tooltip"
                            title="Legal status is the calculated legal status of the patent application and is subject to change."
                            data-bs-html="true"></i>
                        <strong>: </strong>
                        ${patent.patentStatus.split(' ').map(word => capitalise(word)).join(' ')}
                    </p>
                </div>
            </div>

            ${
                patent.inventors && patent.inventors.length > 0 
                ? `<div class="row">
                    <div class="col-md-12">
                        <p class="label-class">
                            <strong>Inventors: </strong>
                            ${patent.inventors.map((inventor) => toTitleCase(inventor.extracted_name.value)).join(', ')}
                        </p>
                    </div>
                </div>` 
                : ''
            }

            ${
                patent.owners && patent.owners.length > 0 
                ? `<div class="row">
                    <div class="col-md-12">
                        <p class="label-class">
                            <strong>Owners: </strong>
                            ${patent.owners.map((owner) => toTitleCase(owner.extracted_name.value)).join(', ')}
                        </p>
                    </div>
                </div>`
                : ''
            }

            ${
                patent.applicants && patent.applicants.length > 0 
                ? `<div class="row">
                    <div class="col-md-12">
                        <p class="label-class">
                            <strong>Applicants: </strong>
                            ${patent.applicants.map((applicant) => toTitleCase(applicant.extracted_name.value)).join(', ')}
                        </p>
                    </div>
                </div>` 
                : ''
            }

            ${
                patent.abstracts && patent.abstracts.length > 0 
                ? `<p>
                    <strong>Abstract: </strong>
                    ${patent.abstracts.map(abstract => `
                        <span class="clamped-text">${abstract.text}</span>
                        <button aria-label="Toggle to show more details" aria-expanded="false" class="more-details read-more-btn" />
                    `).join('')}
                </p>` 
                : ''
            }
        </div>
    `);
    
    return $div[0];
}

function createPublicationCard(publication) {
    const $div = $("<div>")
        .addClass("card bg-light mb-2");

    $div.html(`
        <div class="card-body">
            <div class="card-labels">
                <span></span>
                <span class="badge-label">Publication</span>
            </div>
            <h3>${publication.title}</h3>
            <p>
                <strong>Publisher: </strong>
                ${publication.publisher ? toTitleCase(publication.publisher) : 'No publisher found'}
            </p>
            <p>
                ${
                    publication.publicationDate 
                    ? `<strong>Date: </strong>
                        ${ new Date(publication.publicationDate).getDate() === 1 &&  new Date(publication.publicationDate).getMonth() === 0
                            ?  new Date(publication.publicationDate).getFullYear()
                            :  new Date(publication.publicationDate).getDate() !== 1
                                ? new Date(publication.publicationDate).toLocaleDateString("en-AU")
                                : new Date(publication.publicationDate).toLocaleDateString("en-AU")}`
                    : ''}
            </p>
            <p>
                <strong>DOI: </strong>
                ${
                    publication.doi
                    ? `<a href="https://doi.org/${publication.doi}" target="_blank">
                        ${publication.doi}
                        <i class="fa fa-external-link-alt"></i>
                    </a>`
                    : 'No identifier found'}
            </p>

            ${
                publication.abstractStr 
                ? `
                    <strong>Abstract: </strong> <span class="clamped-text">${publication.abstractStr}</span> 
                    <button aria-label="Toggle to show more details" aria-expanded="false" class="more-details read-more-btn" />
                `
                : ""
            }
        </div>
    `);

    return $div[0];
}